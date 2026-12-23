package it.pagopa.send.deliverypa.infrastructure;

import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import it.pagopa.send.common.legal_notification.domain.PreloadedDocument;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.ApiClient;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.PreLoadRequest;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.PreLoadResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.function.Function;

/**
 * Preload di un documento con l'API delivery B2B (x-api-key), senza passare dal BFF — equivalente
 * di {@code DocumentPreloadService} per quel canale, stesso contratto (metodi omonimi): il
 * mittente non è un parametro esplicito, l'api-key si risolve dall'utente già in
 * {@code CurrentUserSession}, impostato dal chiamante prima di questa chiamata (lo stesso
 * presupposto di {@code LegalNotificationRequestFactory} quando invoca il preload del canale
 * corrente).
 */
@Component
public class DeliveryExternalB2BPADocumentPreloader {

    private static final String TEST_PDF_CLASSPATH = "documents/test-attachment.pdf";
    private static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final String F24_METADATA_CLASSPATH = "documents/f24-metadata.json";
    private static final String JSON_CONTENT_TYPE = "application/json";

    private final ApiClient apiClient;

    public DeliveryExternalB2BPADocumentPreloader(@Qualifier("deliveryExternalPaApiClient") ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public PreloadedDocument preloadTestPdf(String preloadIdx) {
        return preload(preloadIdx, TEST_PDF_CLASSPATH, PDF_CONTENT_TYPE);
    }

    public PreloadedDocument preloadF24Metadata(String preloadIdx) {
        return preload(preloadIdx, F24_METADATA_CLASSPATH, JSON_CONTENT_TYPE);
    }

    private PreloadedDocument preload(String preloadIdx, String classpath, String contentType) {
        try {
            byte[] bytes = readClasspathResource(classpath);
            String sha256 = sha256Base64(bytes);

            Response response = apiClient.newNotification().presignedUploadRequest()
                    .body(List.of(new PreLoadRequest().preloadIdx(preloadIdx).contentType(contentType).sha256(sha256)))
                    .execute(Function.identity());
            if (response.getStatusCode() != 200) {
                throw new IllegalStateException("Preload delivery fallito con status "
                        + response.getStatusCode() + ": " + response.asString());
            }
            PreLoadResponse pre = response.as(new TypeRef<List<PreLoadResponse>>() {}).stream()
                    .filter(r -> preloadIdx.equals(r.getPreloadIdx()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Nessuna risposta di preload per " + preloadIdx));

            uploadFile(pre, bytes, sha256, contentType);
            return new PreloadedDocument(pre.getKey(), "v1", sha256);
        } catch (Exception e) {
            if (e instanceof RuntimeException re) throw re;
            throw new IllegalStateException("Preload documento delivery non riuscito", e);
        }
    }

    private void uploadFile(PreLoadResponse pre, byte[] bytes, String sha256, String contentType)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(pre.getUrl()))
                .header("Content-Type", contentType)
                .header("x-amz-checksum-sha256", sha256)
                .header("x-amz-meta-secret", pre.getSecret())
                .method(pre.getHttpMethod().name(), HttpRequest.BodyPublishers.ofByteArray(bytes))
                .build();
        HttpResponse<String> res = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 300) {
            throw new IllegalStateException("Upload su presigned URL fallito con status "
                    + res.statusCode() + ": " + res.body());
        }
    }

    private byte[] readClasspathResource(String path) throws IOException {
        try (InputStream is = new ClassPathResource(path).getInputStream()) {
            return is.readAllBytes();
        }
    }

    private String sha256Base64(byte[] bytes) throws NoSuchAlgorithmException {
        return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}

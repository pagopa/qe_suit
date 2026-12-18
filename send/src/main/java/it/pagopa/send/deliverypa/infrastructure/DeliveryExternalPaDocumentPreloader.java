package it.pagopa.send.deliverypa.infrastructure;

import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.domain.PreloadedDocument;
import it.pagopa.send.common.user.domain.User;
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
import java.util.Base64;
import java.util.List;
import java.util.function.Function;

/** Preload di un PDF di test con l'API delivery (x-api-key), senza passare dal BFF. */
@Component
public class DeliveryExternalPaDocumentPreloader {

    private static final String TEST_PDF = "documents/test-attachment.pdf";
    private static final String PDF = "application/pdf";

    private final ApiClient apiClient;
    private final CurrentUserSession currentUserSession;

    public DeliveryExternalPaDocumentPreloader(
            @Qualifier("deliveryExternalPaApiClient") ApiClient apiClient,
            CurrentUserSession currentUserSession) {
        this.apiClient = apiClient;
        this.currentUserSession = currentUserSession;
    }

    public PreloadedDocument preload(User sender, String preloadIdx) {
        // la api-key si risolve dall'utente in sessione alla costruzione dell'operazione
        currentUserSession.setUser(sender);
        try {
            byte[] bytes = read();
            String sha256 = Base64.getEncoder()
                    .encodeToString(MessageDigest.getInstance("SHA-256").digest(bytes));

            Response response = apiClient.newNotification().presignedUploadRequest()
                    .body(List.of(new PreLoadRequest()
                            .preloadIdx(preloadIdx).contentType(PDF).sha256(sha256)))
                    .execute(Function.identity());
            if (response.getStatusCode() != 200) {
                throw new IllegalStateException("Preload delivery fallito con status "
                        + response.getStatusCode() + ": " + response.asString());
            }
            PreLoadResponse pre = response.as(new TypeRef<List<PreLoadResponse>>() {}).stream()
                    .filter(r -> preloadIdx.equals(r.getPreloadIdx()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Nessuna risposta di preload per " + preloadIdx));

            upload(pre, bytes, sha256);
            return new PreloadedDocument(pre.getKey(), "v1", sha256);
        } catch (Exception e) {
            if (e instanceof RuntimeException re) throw re;
            throw new IllegalStateException("Preload documento delivery non riuscito", e);
        }
    }

    private void upload(PreLoadResponse pre, byte[] bytes, String sha256) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(pre.getUrl()))
                .header("Content-Type", PDF)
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

    private byte[] read() throws IOException {
        try (InputStream is = new ClassPathResource(TEST_PDF).getInputStream()) {
            return is.readAllBytes();
        }
    }
}

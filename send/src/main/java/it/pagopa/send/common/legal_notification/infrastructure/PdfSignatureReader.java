package it.pagopa.send.common.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Verifica che un documento restituito da SEND sia davvero un PDF, leggendo i suoi primi byte dall'indirizzo firmato
 * del server documentale: un errore del server ha un indirizzo che finisce in ".pdf" ma un contenuto diverso. Lo usano
 * tutti i canali che scaricano documenti (portale e BFF).
 */
@Component
public class PdfSignatureReader {

    private static final String PDF_SIGNATURE = "%PDF-";
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);
    // un solo client per tutti i download: legge pochi byte da URL già firmati, senza stato né autenticazione
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(READ_TIMEOUT).build();

    /** Fallisce se il documento all'indirizzo dato non inizia con la firma dei PDF. */
    public void assertPdf(String url, String description) {
        if (!startsWithPdfSignature(url)) {
            throw new AssertionError(description + " non è un PDF: " + fileName(url));
        }
    }

    /** Fallisce se il documento all'indirizzo dato non è un PDF del tipo richiesto. */
    public void assertPdf(String url, NotificationDocumentType type, String description) {
        if (!type.isTypeOf(fileName(url))) {
            throw new AssertionError(description + " non è del tipo richiesto " + type + ": " + fileName(url));
        }
        assertPdf(url, description);
    }

    /** Il nome del file nell'indirizzo, senza i parametri della firma. */
    public static String fileName(String url) {
        String path = URI.create(url).getPath();
        return path == null ? "" : String.valueOf(Path.of(path).getFileName());
    }

    // solo i primi byte (il file non si scarica per intero né si salva), entro un tempo massimo che copre anche il corpo
    private static boolean startsWithPdfSignature(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Range", "bytes=0-" + (PDF_SIGNATURE.length() - 1))
                .GET()
                .build();
        // la richiesta va annullata se l'attesa finisce prima, altrimenti resta aperta sul client condiviso
        CompletableFuture<HttpResponse<byte[]>> response =
                HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray());
        try {
            byte[] body = response.get(READ_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS).body();
            return body.length >= PDF_SIGNATURE.length() && PDF_SIGNATURE.equals(
                    new String(body, 0, PDF_SIGNATURE.length(), StandardCharsets.US_ASCII));
        } catch (ExecutionException | TimeoutException e) {
            response.cancel(true);
            throw new IllegalStateException("Lettura del documento " + fileName(url) + " non riuscita", e);
        } catch (InterruptedException e) {
            response.cancel(true);
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Lettura del documento " + fileName(url) + " interrotta", e);
        }
    }
}

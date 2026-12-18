package it.pagopa.send.common.legal_notification.infrastructure;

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
    // chiude ogni PDF: se non è alla fine, il file è troncato (un PDF firmato può averne altri prima)
    private static final String PDF_END = "%%EOF";
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);
    // un solo client per tutti i download: legge pochi byte da URL già firmati, senza stato né autenticazione
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(READ_TIMEOUT).build();

    /** Fallisce se il documento all'indirizzo dato non inizia con la firma dei PDF. */
    public void assertPdf(String url, String description) {
        if (!startsWithPdfSignature(url)) {
            throw new AssertionError(description + " non è un PDF: " + fileName(url));
        }
    }

    /** Fallisce se il documento all'indirizzo dato non è un PDF o se il nome del file non inizia come atteso. */
    public void assertPdf(String url, String expectedFilePrefix, String description) {
        assertFileName(url, expectedFilePrefix, description);
        assertPdf(url, description);
    }

    /**
     * Scarica per intero il documento all'indirizzo dato; fallisce se il nome del file non inizia come atteso o se il
     * contenuto non è un PDF completo.
     */
    public byte[] readPdf(String url, String expectedFilePrefix, String description) {
        assertFileName(url, expectedFilePrefix, description);
        byte[] content = send(HttpRequest.newBuilder(URI.create(url)).GET().build(), url);
        String text = new String(content, StandardCharsets.ISO_8859_1);
        if (!text.startsWith(PDF_SIGNATURE) || !text.stripTrailing().endsWith(PDF_END)) {
            throw new AssertionError(description + " non è un PDF completo: " + fileName(url));
        }
        return content;
    }

    /** Il nome del file nell'indirizzo, senza i parametri della firma. */
    public static String fileName(String url) {
        String path = URI.create(url).getPath();
        return path == null ? "" : String.valueOf(Path.of(path).getFileName());
    }

    private static void assertFileName(String url, String expectedFilePrefix, String description) {
        if (!fileName(url).startsWith(expectedFilePrefix)) {
            throw new AssertionError(description + " non è il file atteso " + expectedFilePrefix + ": " + fileName(url));
        }
    }

    // solo i primi byte (il file non si scarica per intero né si salva), entro un tempo massimo che copre anche il corpo
    private static boolean startsWithPdfSignature(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Range", "bytes=0-" + (PDF_SIGNATURE.length() - 1))
                .GET()
                .build();
        return new String(send(request, url), StandardCharsets.US_ASCII).startsWith(PDF_SIGNATURE);
    }

    private static byte[] send(HttpRequest request, String url) {
        // la richiesta va annullata se l'attesa finisce prima, altrimenti resta aperta sul client condiviso
        CompletableFuture<HttpResponse<byte[]>> response =
                HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray());
        try {
            return response.get(READ_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS).body();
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

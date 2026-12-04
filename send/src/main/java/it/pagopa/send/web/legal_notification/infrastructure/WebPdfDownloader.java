package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.web.infrastructure.WebBrowserLocation;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Scarica il PDF che il portale apre nel browser dopo il click su un documento. Il portale non salva file: chiede a
 * SEND l'indirizzo del documento e ci porta il browser, quindi si attende che il browser arrivi su un PDF. Che sia
 * davvero un PDF lo dicono i suoi primi byte, letti dallo stesso indirizzo: un errore del server documentale ha un
 * indirizzo che finisce in ".pdf" ma un contenuto diverso.
 */
@Component
@RequiredArgsConstructor
public class WebPdfDownloader {

    private static final Duration OPEN_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration OPEN_INTERVAL = Duration.ofSeconds(1);
    private static final String PDF_EXTENSION = ".pdf";
    private static final String PDF_SIGNATURE = "%PDF-";
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);
    // un solo client per tutti i download: legge pochi byte da URL già firmati, senza stato né autenticazione
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(READ_TIMEOUT).build();

    private final WebBrowserLocation browserLocation;

    /**
     * Va chiamato subito dopo il click su un documento fatto da una pagina del portale: il primo PDF a cui arriva il
     * browser è quello del documento.
     *
     * @return il nome del file PDF scaricato
     */
    public String downloadPdfFromCurrentUrl() {
        // la pagina del portale da cui si è cliccato (contiene lo IUN), per il messaggio d'errore
        String clickedFrom = browserLocation.currentUrl();
        String url = PollingUtils.pollUntil(
                        this::pdfUrl,
                        Optional::isPresent,
                        OPEN_TIMEOUT,
                        OPEN_INTERVAL,
                        "Il browser non arriva su un PDF dopo il click dalla pagina " + clickedFrom)
                .orElseThrow();
        if (!startsWithPdfSignature(url)) {
            throw new AssertionError("Il documento aperto dalla pagina " + clickedFrom + " non è un PDF: " + fileName(url));
        }
        return fileName(url);
    }

    private Optional<String> pdfUrl() {
        String url = browserLocation.currentUrl();
        return fileName(url).toLowerCase().endsWith(PDF_EXTENSION) ? Optional.of(url) : Optional.empty();
    }

    // solo i primi byte (il file non si scarica per intero né si salva), entro un tempo massimo che copre anche il corpo
    private static boolean startsWithPdfSignature(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Range", "bytes=0-" + (PDF_SIGNATURE.length() - 1))
                .GET()
                .build();
        try {
            byte[] body = HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray())
                    .get(READ_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
                    .body();
            return body.length >= PDF_SIGNATURE.length() && PDF_SIGNATURE.equals(
                    new String(body, 0, PDF_SIGNATURE.length(), StandardCharsets.US_ASCII));
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Lettura del documento " + fileName(url) + " non riuscita", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Lettura del documento " + fileName(url) + " interrotta", e);
        }
    }

    private static String fileName(String url) {
        String path = URI.create(url).getPath();
        return path == null ? "" : String.valueOf(Path.of(path).getFileName());
    }
}

package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.infrastructure.PdfSignatureReader;
import it.pagopa.send.web.infrastructure.WebBrowserLocation;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/**
 * Scarica il PDF che il portale apre nel browser dopo il click su un documento. Il portale non salva file: chiede a
 * SEND l'indirizzo del documento e ci porta il browser, quindi si attende che il browser arrivi su un PDF e se ne
 * verificano i primi byte.
 */
@Component
@RequiredArgsConstructor
public class WebPdfDownloader {

    private static final Duration OPEN_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration OPEN_INTERVAL = Duration.ofSeconds(1);
    private static final String PDF_EXTENSION = ".pdf";

    private final WebBrowserLocation browserLocation;
    private final PdfSignatureReader pdfSignatureReader;

    /**
     * Va chiamato subito dopo il click su un documento fatto da una pagina del portale: il primo PDF a cui arriva il
     * browser è quello del documento.
     *
     * @return il nome del file PDF scaricato
     */
    public String downloadPdfFromCurrentUrl() {
        // la pagina del portale da cui si è cliccato (contiene lo IUN), per il messaggio d'errore
        String clickedFrom = browserLocation.currentUrl();
        String url = waitForPdf(clickedFrom);
        pdfSignatureReader.assertPdf(url, "Il documento aperto dalla pagina " + clickedFrom);
        return PdfSignatureReader.fileName(url);
    }

    /** Come {@link #downloadPdfFromCurrentUrl()}, ma fallisce anche se il nome del file non inizia come atteso. */
    public String downloadPdfFromCurrentUrl(String expectedFilePrefix) {
        String clickedFrom = browserLocation.currentUrl();
        String url = waitForPdf(clickedFrom);
        pdfSignatureReader.assertPdf(url, expectedFilePrefix, "Il documento aperto dalla pagina " + clickedFrom);
        return PdfSignatureReader.fileName(url);
    }

    /** Come {@link #downloadPdfFromCurrentUrl(String)}, ma restituisce il contenuto del file, letto per intero. */
    public byte[] readPdfFromCurrentUrl(String expectedFilePrefix) {
        String clickedFrom = browserLocation.currentUrl();
        return pdfSignatureReader.readPdf(waitForPdf(clickedFrom), expectedFilePrefix,
                "Il documento aperto dalla pagina " + clickedFrom);
    }

    private String waitForPdf(String clickedFrom) {
        return PollingUtils.pollUntil(
                        this::pdfUrl,
                        Optional::isPresent,
                        OPEN_TIMEOUT,
                        OPEN_INTERVAL,
                        "Il browser non arriva su un PDF dopo il click dalla pagina " + clickedFrom)
                .orElseThrow();
    }

    private Optional<String> pdfUrl() {
        String url = browserLocation.currentUrl();
        return PdfSignatureReader.fileName(url).toLowerCase().endsWith(PDF_EXTENSION) ? Optional.of(url) : Optional.empty();
    }
}

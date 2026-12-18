package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.send.common.legal_notification.infrastructure.PdfSignatureReader;
import it.pagopa.send.generated.openapi.clients.bff.model.BffDocumentDownloadMetadataResponse;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.function.Supplier;

/**
 * Scarica un documento di una notifica dal BFF: il BFF restituisce l'indirizzo firmato del file, o un tempo di attesa
 * se il documento non è ancora pronto. Si ripete la richiesta finché c'è l'indirizzo, poi si verificano i primi byte
 * del file; un errore del BFF fallisce subito, senza essere scambiato per un documento ancora da preparare.
 */
@Component
@RequiredArgsConstructor
public class BffDocumentDownloader {

    private static final Duration READY_TIMEOUT = Duration.ofMinutes(2);
    private static final Duration READY_INTERVAL = Duration.ofSeconds(5);

    private final PdfSignatureReader pdfSignatureReader;

    /** @return il nome del file PDF scaricato */
    public String downloadPdf(Supplier<TestChain<BffDocumentDownloadMetadataResponse>> download, String description) {
        BffDocumentDownloadMetadataResponse document = waitUntilReady(download, description);
        pdfSignatureReader.assertPdf(document.getUrl(), description);
        return document.getFilename();
    }

    /** Come {@link #downloadPdf(Supplier, String)}, ma fallisce anche se il nome del file non inizia come atteso. */
    public String downloadPdf(Supplier<TestChain<BffDocumentDownloadMetadataResponse>> download,
                              String expectedFilePrefix, String description) {
        BffDocumentDownloadMetadataResponse document = waitUntilReady(download, description);
        pdfSignatureReader.assertPdf(document.getUrl(), expectedFilePrefix, description);
        return document.getFilename();
    }

    /** @return il contenuto del file PDF, letto per intero */
    public byte[] readPdf(Supplier<TestChain<BffDocumentDownloadMetadataResponse>> download, String expectedFilePrefix,
                          String description) {
        return pdfSignatureReader.readPdf(waitUntilReady(download, description).getUrl(), expectedFilePrefix, description);
    }

    private static BffDocumentDownloadMetadataResponse waitUntilReady(
            Supplier<TestChain<BffDocumentDownloadMetadataResponse>> download, String description) {
        return PollingUtils.pollUntil(
                () -> read(download.get(), description),
                response -> response.getUrl() != null,
                READY_TIMEOUT,
                READY_INTERVAL,
                description + " non è pronto");
    }

    private static BffDocumentDownloadMetadataResponse read(TestChain<BffDocumentDownloadMetadataResponse> download,
                                                            String description) {
        ApiResponse response = (ApiResponse) download.withoutPolling().getRaw();
        if (!response.is2xxSuccessful()) {
            throw new IllegalStateException("Download rifiutato per " + description + ": HTTP " + response.getStatusCode()
                    + " " + new String(response.asByteArray(), StandardCharsets.UTF_8));
        }
        return response.as(BffDocumentDownloadMetadataResponse.class);
    }
}

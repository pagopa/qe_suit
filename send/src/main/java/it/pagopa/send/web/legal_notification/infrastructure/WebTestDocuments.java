package it.pagopa.send.web.legal_notification.infrastructure;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * File di test caricati dal portale della PA nella creazione di una notifica, come percorsi assoluti: sono gli stessi
 * che il canale BFF carica con il preload.
 */
final class WebTestDocuments {

    private static final String TEST_DOCUMENT = "documents/test-attachment.pdf";
    private static final String TEST_F24_METADATA = "documents/f24-metadata.json";

    private WebTestDocuments() {
    }

    /** PDF usato come atto da notificare e come avviso pagoPA. */
    static String document() {
        return resourcePath(TEST_DOCUMENT);
    }

    /** Metadati di un modello F24. */
    static String f24Metadata() {
        return resourcePath(TEST_F24_METADATA);
    }

    private static String resourcePath(String classpathResource) {
        try {
            return new ClassPathResource(classpathResource).getFile().getAbsolutePath();
        } catch (IOException e) {
            throw new UncheckedIOException("File di test non trovato: " + classpathResource, e);
        }
    }
}

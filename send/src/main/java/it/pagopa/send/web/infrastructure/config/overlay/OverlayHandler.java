package it.pagopa.send.web.infrastructure.config.overlay;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;

/**
 * Gestore di un elemento che può coprire la pagina e intercettare le interazioni (banner, modali, filtri scuri).
 * {@link OverlayAwareAdapter} lo interroga prima di ogni interazione: ogni progetto registra i gestori dei propri
 * overlay senza toccare il meccanismo.
 */
public interface OverlayHandler {

    /**
     * Dice se l'overlay copre la pagina e va chiuso prima di interagire. Deve rispondere subito, senza attese: viene
     * chiamato prima di ogni interazione.
     */
    boolean isBlocking(IWebPresentationApiAdapter adapter);

    /**
     * Chiude l'overlay, attendendo se serve che diventi chiudibile (per esempio la fine di una dissolvenza).
     */
    void dismiss(IWebPresentationApiAdapter adapter);

    /**
     * Dice se l'errore di un'interazione è dovuto a questo overlay, per ripeterla dopo averlo chiuso.
     */
    boolean intercepted(Throwable error);
}

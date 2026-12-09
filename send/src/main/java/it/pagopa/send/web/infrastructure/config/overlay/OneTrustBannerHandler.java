package it.pagopa.send.web.infrastructure.config.overlay;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;

/**
 * Banner dei cookie OneTrust dei portali SEND e di OneID, con gli id definiti in {@link OneTrustBanner}. Compare in ritardo e in dissolvenza, soprattutto sotto
 * carico, e il suo filtro scuro intercetta i clic su qualunque pagina.
 * <p>
 * Copre la pagina se nel DOM c'è il filtro o il banner e il consenso del dominio corrente manca ancora: il banner
 * accettato resta nel DOM nascosto, ed è il cookie di consenso a dire che non va più gestito. Il consenso vale per un
 * solo dominio, quindi il banner va accettato di nuovo passando, per esempio, da OneID a un portale SEND.
 */
public class OneTrustBannerHandler implements OverlayHandler {

    private static final String BANNER = "//*[@id=\"" + OneTrustBanner.BANNER_ID + "\"]";
    // il filtro scuro sta fuori dal banner e copre tutta la pagina
    private static final XPathSelector OVERLAY =
            XPathSelector.of("//*[contains(@class,\"onetrust-pc-dark-filter\")] | " + BANNER);
    private static final XPathSelector ACCEPT_BUTTON =
            XPathSelector.of(BANNER + "//*[@id=\"" + OneTrustBanner.ACCEPT_BUTTON_ID + "\"]");
    // cookie che OneTrust scrive, per dominio, quando il banner viene chiuso
    private static final String CONSENT_COOKIE = "OptanonAlertBoxClosed";
    private static final long BUTTON_WAIT_MILLIS = 10_000;
    private static final long POLL_MILLIS = 250;

    // exists risponde subito (nessun timeout di attesa): senza banner costa una sola ricerca nel DOM
    @Override
    public boolean isBlocking(IWebPresentationApiAdapter adapter) {
        return adapter.exists(OVERLAY, FindPolicy.PRESENT) && adapter.getCookieValue(CONSENT_COOKIE).isEmpty();
    }

    // il pulsante diventa cliccabile alla fine della dissolvenza
    @Override
    public void dismiss(IWebPresentationApiAdapter adapter) {
        long deadline = System.currentTimeMillis() + BUTTON_WAIT_MILLIS;
        while (!adapter.exists(ACCEPT_BUTTON, FindPolicy.VISIBLE)) {
            if (System.currentTimeMillis() >= deadline) {
                return;
            }
            try {
                Thread.sleep(POLL_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        adapter.click(ACCEPT_BUTTON);
    }

    @Override
    public boolean intercepted(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t.getMessage() != null && t.getMessage().contains("onetrust")) {
                return true;
            }
        }
        return false;
    }
}

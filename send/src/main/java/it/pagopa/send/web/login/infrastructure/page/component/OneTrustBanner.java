package it.pagopa.send.web.login.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;

import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@XPath("//*[@id=\"onetrust-banner-sdk\"]")
public interface OneTrustBanner extends Component {

    String ACCEPT_BUTTON_ID = "onetrust-accept-btn-handler";
    // cookie che OneTrust scrive, per dominio, quando il banner viene chiuso: se c'è, il banner non compare
    String CONSENT_COOKIE = "OptanonAlertBoxClosed";
    long BANNER_WAIT_MILLIS = 5000;
    long BANNER_POLL_MILLIS = 250;

    @XPath(".//*[@id=\"onetrust-accept-btn-handler\"]")
    Button acceptButton();

    @XPath(".//*[@id=\"onetrust-reject-all-handler\"]")
    Clickable rejectButton();

    // valore del cookie come lo scrive OneTrust: la data del consenso
    static String consentCookieValue() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS).toString();
    }

    // dominio del portale a cui il cookie va scritto, dall'indirizzo di una sua pagina
    static String consentCookieDomain(String portalUrl) {
        return URI.create(portalUrl).getHost();
    }

    default void accept(){
        acceptButton().click();
    }

    // il pulsante se c'è, altrimenti il body: la ricerca trova sempre un elemento e non attende un banner assente
    @XPath("//*[@id=\"onetrust-banner-sdk\"]//*[@id=\"onetrust-accept-btn-handler\"]"
            + " | //body[not(//*[@id=\"onetrust-banner-sdk\"]//*[@id=\"onetrust-accept-btn-handler\"])]")
    Button acceptButtonOrBody();

    /**
     * Accetta i cookie se il pulsante è visibile. Il banner si carica dopo la pagina, quindi lo si attende per al
     * massimo {@value #BANNER_WAIT_MILLIS} ms, invece dei 60 secondi della ricerca di un elemento assente.
     * Il body mantiene risolvibile la ricerca quando il banner non c'è; il pulsante può restare nel DOM nascosto, e
     * Selenium ne restituisce il testo solo se è visibile.
     */
    default void acceptIfShown(){
        long deadline = System.currentTimeMillis() + BANNER_WAIT_MILLIS;
        while (true) {
            var button = acceptButtonOrBody().get(FindPolicy.PRESENT)
                    .filter(element -> ACCEPT_BUTTON_ID.equals(element.getAttributes().get("id")));
            if (button.isPresent()) {
                String text = button.get().getText();
                if (text != null && !text.isBlank()) {
                    acceptButton().click();
                }
                return;
            }
            if (System.currentTimeMillis() >= deadline) {
                return;
            }
            try {
                Thread.sleep(BANNER_POLL_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /**
     * Come {@link #acceptIfShown()}, ma prima attende che il pulsante sia visibile, per al massimo
     * {@value #BANNER_WAIT_MILLIS} ms: sia se il banner non è ancora nel DOM sia se è in dissolvenza. Da usare solo dove
     * il banner compare a ogni apertura della pagina, perché un banner assente costerebbe l'attesa intera.
     */
    default void acceptWhenVisible() {
        long deadline = System.currentTimeMillis() + BANNER_WAIT_MILLIS;
        while (!acceptButtonVisible() && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(BANNER_POLL_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        acceptIfShown();
    }

    // pulsante nel DOM e visibile: Selenium ne restituisce il testo solo se è visibile
    private boolean acceptButtonVisible() {
        return acceptButtonOrBody().get(FindPolicy.PRESENT)
                .filter(element -> ACCEPT_BUTTON_ID.equals(element.getAttributes().get("id")))
                .map(element -> element.getText() != null && !element.getText().isBlank())
                .orElse(false);
    }

    default void reject(){
        rejectButton().click();
    }
}

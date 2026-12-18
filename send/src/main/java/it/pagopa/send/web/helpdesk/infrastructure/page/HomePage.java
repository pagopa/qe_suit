package it.pagopa.send.web.helpdesk.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.send.web.helpdesk.infrastructure.page.component.HelpdeskHeader;

import java.util.List;

/**
 * {@code {baseUrl}/}
 * Home dell'Helpdesk: una card per ogni funzionalità a cui l'utente ha accesso, ciascuna con titolo e freccia, che apre
 * la pagina della funzionalità. Senza permessi la home mostra solo un messaggio al posto delle card.
 * Testi e stato iniziale sono verificati da {@code WebHelpdeskHomeContractTest}.
 */
@Url("${url.notifiche.helpdesk.base}")
public interface HomePage extends Page {

    HelpdeskHeader header();

    @XPath("//*[contains(@class, 'MuiCard-root')]")
    List<HomeCard> cards();

    @XPath("//*[@id=\"ricercaEdEstrazioneDati\"]")
    HomeCard ricercaEdEstrazioneDati();

    @XPath("//*[@id=\"monitoraggioPiattaformaNotifiche\"]")
    HomeCard monitoraggioPiattaformaNotifiche();

    @XPath("//*[@id=\"gestioneGare\"]")
    HomeCard gestioneGare();

    @XPath("//*[@id=\"gestioneAggregazioniApiKey\"]")
    HomeCard gestioneAggregazioniApiKey();

    @XPath("//*[@id=\"trasferimentoPa\"]")
    HomeCard trasferimentoPa();

    @XPath("//*[@id=\"gestioneAutorizzazioniApiKey\"]")
    HomeCard gestioneAutorizzazioniApiKey();

    /**
     * Card di navigazione: titolo in alto, freccia in basso a destra.
     */
    interface HomeCard extends Card {
        // stile h5, id "cardTitle-{id della card}"
        @XPath(".//*[starts-with(@id, 'cardTitle-')]")
        Readable<String> title();

        // icona ArrowForward, id "iconArrow-{id della card}"
        @XPath(".//*[starts-with(@id, 'iconArrow-')]")
        Component arrow();
    }

    @Override
    default void assertLoaded() {
        header().logoutButton().assertLoaded();
    }
}

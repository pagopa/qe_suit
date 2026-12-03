package it.pagopa.interop.web.eservice.infrastructure.suit.page;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Drawer;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.EServiceCatalogCard;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Drawer di dettaglio di un caso d'uso, aperto da "Scopri di più" sulla card della sezione "Esempi pratici".
 * Mappato sullo stato di un ente senza fruizioni attive (elenco unico di e-service collegati).
 */
public interface UseCaseDrawer extends Drawer {

    String BTN_READ_MORE = "Leggi tutto";
    String LINKED_ESERVICES_TITLE = "E-service collegati a questo caso d'uso";

    @Override
    @XPath(".//button[@aria-label='Chiudi il drawer']")
    Clickable closeButton();

    @XPath(".//h6")
    Label title();

    @XPath(".//h6/parent::div/following-sibling::p")
    Label description();

    // Link esterno all'approfondimento del caso d'uso
    @XPath(".//a[@aria-label='" + BTN_READ_MORE + "']")
    Button readMoreLink();

    @XPath(".//p[contains(normalize-space(), 'collegati a questo caso')]")
    Label linkedEServicesTitle();

    List<EServiceCatalogCard> eServiceCards();

    default List<String> eServiceNames() {
        return eServiceCards().stream()
                .map(card -> card.eServiceName().read().trim())
                .toList();
    }

    /**
     * Apre il dettaglio dell'e-service indicato cliccando su "Vai all'e-service".
     */
    default void openEService(String eServiceName) {
        eServiceCards().stream()
                .filter(card -> eServiceName.equals(card.eServiceName().read().trim()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "E-service '" + eServiceName + "' non presente nel drawer del caso d'uso."
                ))
                .goToEServiceButton()
                .click();
    }
}

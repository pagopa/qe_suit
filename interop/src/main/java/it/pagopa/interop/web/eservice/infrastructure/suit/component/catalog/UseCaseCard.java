package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;

/**
 * Card di un caso d'uso nella sezione "Esempi pratici" della tab "In evidenza".
 */
@XPath(".//*[contains(@class, 'MuiCard-root')]")
public interface UseCaseCard extends Card {

    String BTN_DISCOVER_MORE = "Scopri di più";

    // Chip con il numero di e-service coinvolti (es. "5 E-SERVICE")
    @XPath(".//*[contains(@class, 'MuiChip-root')]")
    Chip eServiceCountChip();

    // Categoria del caso d'uso (es. "SERVIZI AL CITTADINO")
    @XPath(".//span[contains(@class, 'MuiTypography-caption-semibold')]")
    Label category();

    // Il titolo è duplicato nel DOM per il layout responsive: si usa quello accanto all'icona
    @XPath(".//div[contains(@class, 'MuiGrid-grid-xs-true')]//h6")
    Label title();

    @XPath(".//button[normalize-space()='" + BTN_DISCOVER_MORE + "']")
    Button discoverMoreButton();

    default int eServiceCount() {
        String text = eServiceCountChip().text().read().trim();
        return Integer.parseInt(text.split("\\s+")[0]);
    }

    /**
     * Apre il drawer di dettaglio del caso d'uso.
     */
    default void open() {
        discoverMoreButton().click();
    }
}

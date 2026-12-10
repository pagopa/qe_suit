package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

/**
 * Drawer "Filtri avanzati" della tab "Template finalità" del dettaglio e-service (Figma p34).
 * Mappato da Figma senza HTML: selettori ancorati ai testi, da confermare al primo run.
 */
public interface EServicePurposeTemplatesFiltersDrawer extends Component {

    String TITLE = "Filtri avanzati";
    String SECTION_TARGET_TENANT = "Ente destinatario";
    String BTN_REMOVE_FILTERS = "Rimuovi filtri";
    String BTN_APPLY_FILTERS = "Applica filtri";

    @XPath(".//*[self::h5 or self::h6 or self::h2][normalize-space()='" + TITLE + "']")
    Label title();

    @XPath(".//*[normalize-space()='" + SECTION_TARGET_TENANT + "']")
    Label targetTenantTitle();

    // Opzioni della sezione "Ente destinatario" (checkbox o radio MUI: si clicca la label)
    @XPath(".//label[contains(@class, 'MuiFormControlLabel-root')]")
    List<Button> targetTenantOptions();

    @XPath(".//button[normalize-space()='" + BTN_REMOVE_FILTERS + "']")
    Button removeFiltersButton();

    @XPath(".//button[normalize-space()='" + BTN_APPLY_FILTERS + "']")
    Button applyFiltersButton();

    /**
     * Seleziona la prima opzione di "Ente destinatario" e applica i filtri.
     */
    default void applyFirstTargetTenantFilter() {
        targetTenantOptions().get(0).click();
        applyFiltersButton().click();
    }
}

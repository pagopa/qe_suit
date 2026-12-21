package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;

/**
 * Pagina "Visualizza raccolta": istanze di un template e-service raggruppate nel catalogo.
 * Raggiunta dal catalogo tramite "Vai alla raccolta" (l'URL non è noto), quindi mappata come Component
 * esposto da {@code EServiceCatalogPage#collectionView()}.
 * Ricerca solo per parola chiave ed erogatore: nessun filtro avanzato.
 */
public interface EServiceCollectionView extends AllEServicesPanel {

    String BREADCRUMB_LAST = "Visualizza raccolta";
    String ALERT_TITLE = "Questa è una raccolta di e-service";
    String ALERT_DESCRIPTION_PATTERN = "^Tutti gli e-service di questa pagina sono stati creati dal template .+ di .+\\.$";
    String BTN_VIEW_TEMPLATE = "Visualizza template";

    Breadcrumbs breadcrumbs();

    //----------HEADER---------
    // Nome del template
    @XPath(".//h1")
    Label title();

    // Descrizione del template
    @XPath(".//h1/parent::div/following-sibling::p")
    Label description();

    //----------ALERT INFORMATIVO---------
    @XPath(".//*[@role='alert']//*[contains(@class, 'MuiAlertTitle-root')]")
    Label alertTitle();

    @XPath(".//*[@role='alert']//p[contains(normalize-space(), 'creati dal template')]")
    Label alertDescription();

    // Link al dettaglio del template e-service
    @XPath(".//*[@role='alert']//a[normalize-space()='" + BTN_VIEW_TEMPLATE + "']")
    Button viewTemplateLink();

    //----------RICERCA, CONTATORE, ORDINAMENTO, ISTANZE, PAGINAZIONE---------
    // Stessa struttura della tab "Tutti gli e-service": selettori ereditati da AllEServicesPanel
    // (qui "Filtri avanzati" è assente). Alias per leggibilità nei test.
    default AllEServicesPanel instancesPanel() {
        return this;
    }

    default void assertLoaded() {
        org.assertj.core.api.Assertions.assertThat(breadcrumbs().getLastItemText())
                .as("Ultimo breadcrumb").isEqualTo(BREADCRUMB_LAST);
        alertTitle().readAndAssert(ALERT_TITLE);
    }
}

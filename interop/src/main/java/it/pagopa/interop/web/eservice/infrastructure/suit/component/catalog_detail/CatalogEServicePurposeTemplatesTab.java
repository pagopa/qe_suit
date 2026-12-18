package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;

public interface CatalogEServicePurposeTemplatesTab extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//h2/following::p[1]")
    Label sectionDescription();

    @XPath(".//input[@name='q'] | .//*[contains(@class,'MuiFormControl-root')][.//label[normalize-space(.)='Nome template']]//input")
    TextField templateNameFilter();

    @XPath(".//input[@name='creatorIds'] | .//*[contains(@class,'MuiFormControl-root')][.//label[normalize-space(.)='Nome creatore']]//input")
    TextField creatorNameFilter();

    @XPath(".//button[normalize-space(.)='Cerca']")
    Button searchButton();

    @XPath(".//*[self::p or self::span or self::div][contains(normalize-space(.),'risultati') and not(.//*[contains(normalize-space(.),'risultati')])] | .//p[contains(normalize-space(.),'risultati')]")
    Label resultsCounter();

    @XPath(".//button[normalize-space(.)='Filtri avanzati']")
    Button advancedFiltersButton();

    @XPath(".//*[@role='status']//*[normalize-space(.)='Non ci sono elementi da mostrare']")
    Label emptyStateTitle();

    @XPath(".//*[@role='status']//*[normalize-space(.)='Al momento non è disponibile nessun template finalità']")
    Label emptyStateDescription();
}


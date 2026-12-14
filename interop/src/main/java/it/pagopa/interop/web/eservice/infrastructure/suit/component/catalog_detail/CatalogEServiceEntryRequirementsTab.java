package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;

public interface CatalogEServiceEntryRequirementsTab extends Component {

    @XPath(".//h2")
    Label thresholdsAndAttributesTitle();

    @XPath(".//h2/following::p[1]")
    Label thresholdsAndAttributesDescription();

    @XPath(".//h3[normalize-space(.)='Soglie di chiamate API']")
    Label apiCallsThresholdTitle();

    @XPath(".//p[normalize-space(.)='Soglia giornaliera per fruitore']")
    Label consumerDailyThresholdLabel();

    @XPath(".//p[normalize-space(.)='Soglia giornaliera per fruitore']/parent::div/following-sibling::div")
    Label consumerDailyThresholdValue();

    @XPath(".//p[normalize-space(.)='Soglia giornaliera totale']")
    Label totalDailyThresholdLabel();

    @XPath(".//p[normalize-space(.)='Soglia giornaliera totale']/parent::div/following-sibling::div")
    Label totalDailyThresholdValue();

    @XPath(".//h3[normalize-space(.)='Attributi']")
    Label attributesTitle();

    @XPath(".//*[normalize-space(.)='Questo e-service non richiede attributi']")
    Label noAttributesRequiredMessage();
}


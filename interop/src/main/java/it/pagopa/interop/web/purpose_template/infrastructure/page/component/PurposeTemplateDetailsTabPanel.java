package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;

public interface PurposeTemplateDetailsTabPanel extends Component {

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]")
    PurposeTemplateGeneralInfoSection generalInfoSection();

    @XPath(".//section[.//h2[normalize-space()='E-service e template e-service suggeriti']]")
    PurposeTemplateLinkedResourcesSection linkedResourcesSection();

    @XPath(".//section[.//h2[normalize-space()='Documentazione']]")
    PurposeTemplateDocumentationSection documentationSection();

    @XPath(".//section[.//h2[normalize-space()='Stima di carico suggerita']]")
    PurposeTemplateThresholdSection thresholdSection();
}


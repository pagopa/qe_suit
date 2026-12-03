package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.eservice_template.infrastructure.page.component.ConsumerEServiceTemplateGeneralInfoSection;
import it.pagopa.interop.web.eservice_template.infrastructure.page.component.ConsumerEServiceTemplateTechnicalInfoSection;
import it.pagopa.interop.web.eservice_template.infrastructure.page.component.EServiceTemplateThresholdsAndAttributesSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;

@Url("${interop.web.consumer-e-service-template-catalog}/${eServiceTemplateId}/${eServiceTemplateVersionId}")
public interface ConsumerEServiceTemplateDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//a[normalize-space()='Torna al catalogo'] | .//button[normalize-space()='Torna al catalogo']")
    Button backToCatalogButton();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//div[contains(@class,'MuiChip-root')]")
    Chip statusChip();

    @XPath(".//button[normalize-space()='Usa template']")
    Button useTemplateButton();

    @XPath(".//button[@role='tab' and contains(.,'Dettagli template')]")
    Button detailsTabButton();

    @XPath(".//button[@role='tab' and contains(.,'Istanze generate')]")
    Button instancesTabButton();

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]")
    ConsumerEServiceTemplateGeneralInfoSection generalInfoSection();

    @XPath(".//section[.//h2[normalize-space()='Specifiche tecniche e-service']]")
    ConsumerEServiceTemplateTechnicalInfoSection technicalInfoSection();

    @XPath(".//section[.//h2[normalize-space()='Soglie e attributi']]")
    EServiceTemplateThresholdsAndAttributesSection thresholdsAndAttributesSection();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                ()->breadcrumbs().getPath().equals("Erogazione/Template e-service/Visualizza template")
                        && !pageTitle().read().isBlank(),
                isLoaded -> isLoaded,
                "ConsumerEServiceTemplateDetailsPage not loaded"
        );
    }
}


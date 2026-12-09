package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.Stepper;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.GeneralInfoCreateStep;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/template-eservice/crea")
public interface ProducerEServiceTemplateCreatePage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//a[contains(@class, 'MuiButton-root') and contains(@href, '/erogazione/template-eservice')]")
    Link backToTemplatesLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//p[contains(., '*Campi obbligatori')]")
    Label requiredFieldsLabel();

    Stepper stepper();

    GeneralInfoCreateStep generalInfoStep();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> "Erogazione/I miei template e-service/Crea Template E-Service".equals(breadcrumbs().getPath())
                        && "Crea template di e-service".equals(pageTitle().read()),
                isLoaded -> isLoaded,
                "ProducerEServiceTemplateCreatePage not loaded"
        );
    }
}


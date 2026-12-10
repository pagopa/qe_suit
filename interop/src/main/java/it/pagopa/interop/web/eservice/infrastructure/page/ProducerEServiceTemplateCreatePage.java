package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.Stepper;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.GeneralInfoCreateStep;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/template-eservice/crea")
public interface ProducerEServiceTemplateCreatePage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//p[contains(., '*Campi obbligatori')]")
    Label requiredFieldsLabel();

    Stepper stepper();

    GeneralInfoCreateStep generalInfoStep();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Purpose edit page did not load within the expected time"
        );
    }
}


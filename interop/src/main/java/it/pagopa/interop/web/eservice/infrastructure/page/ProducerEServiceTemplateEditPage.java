package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.*;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.AdditionalInfoStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.GeneralInfoStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.TechnicalSpecsStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.ThresholdsAndAttributesStep;

@Url("${interop.web.base-url}/erogazione/template-eservice/${eserviceTemplateId}/${versionId}/modifica")
public interface ProducerEServiceTemplateEditPage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body1')]")
    Label pageDescription();

    @XPath(".//div[contains(@class, 'MuiAlert-root')]")
    Alert infoAlert();

    Stepper stepper();

    GeneralInfoStep generalInfoStep();

    ThresholdsAndAttributesStep thresholdsAndAttributesStep();

    TechnicalSpecsStep technicalSpecsStep();

    AdditionalInfoStep additionalInfoStep();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    @Override
    default void assertLoaded() {
    }
}
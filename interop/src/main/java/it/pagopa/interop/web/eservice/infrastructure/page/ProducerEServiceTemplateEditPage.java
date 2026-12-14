package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.*;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.AdditionalInfoStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.GeneralInfoStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.TechnicalSpecsStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.ThresholdsAndAttributesStep;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/template-eservice/${eserviceTemplateId}/${versionId}/modifica")
public interface ProducerEServiceTemplateEditPage extends Page {
    Breadcrumbs breadcrumbs();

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

    ProducerEServiceTemplateSummaryPage summaryPage();

    default void proceedToSummary() {
        generalInfoStep().saveDraftButton().click();
        waitForActiveStep(1, "Step 2 (Soglie e attributi) did not become active");

        thresholdsAndAttributesStep().saveDraftButton().click();
        waitForActiveStep(2, "Step 3 (Specifiche tecniche) did not become active");

        technicalSpecsStep().saveDraftButton().click();
        PollingUtils.pollUntil(
                () -> additionalInfoStep().goToSummaryButton().get(Gettable.FindPolicy.CLICKABLE).isPresent(),
                Boolean::booleanValue,
                "Step 4 (Informazioni aggiuntive) did not show 'Vai al riepilogo'"
        );

        additionalInfoStep().goToSummaryButton().click();
    }

    private void waitForActiveStep(int stepIndex, String errorMessage) {
        PollingUtils.pollUntil(
                () -> {
                    var steps = stepper().steps();
                    if (steps.size() <= stepIndex) {
                        return false;
                    }
                    var step = steps.get(stepIndex);
                    return step.isActive() || step.isActiveOnLabel();
                },
                Boolean::booleanValue,
                errorMessage
        );
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().read(),
                text -> text != null && !text.isBlank(),
                "Producer E-Service Template Edit Page is not loaded yet. Title is blank"
        );
        PollingUtils.pollUntil(
                () -> generalInfoStep().saveDraftButton().get(Gettable.FindPolicy.CLICKABLE).isPresent(),
                Boolean::booleanValue,
                "Producer E-Service Template Edit Page 'Salva bozza e prosegui' button is not clickable"
        );
    }
}
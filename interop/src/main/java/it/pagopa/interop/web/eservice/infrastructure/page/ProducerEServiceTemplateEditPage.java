package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Stepper;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper.EServiceTemplateGeneralDataCompiledStep;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_form.EServiceTemplateGeneralDataForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.additional_info_form.EServiceTemplateAdditionalInfoForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.technical_specs_form.EServiceTemplateTechnicalSpecsForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.threshold_attribute_form.ThresholdAndAttributeForm;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/template-eservice/${eserviceTemplateId}/${versionId}/modifica")
public interface ProducerEServiceTemplateEditPage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body1')]")
    Label pageDescription();

    @XPath(".//*[not(*) and normalize-space(.)='*Campi obbligatori']")
    Label requiredFieldsLabel();

    @XPath(".//div[contains(@class, 'MuiAlert-root')]")
    Alert infoAlert();

    Stepper stepper();

    EServiceTemplateGeneralDataForm generalDataForm();

    ThresholdAndAttributeForm thresholdAndAttributeForm();

    EServiceTemplateTechnicalSpecsForm technicalSpecsForm();

    EServiceTemplateAdditionalInfoForm additionalInfoForm();

    EServiceTemplateGeneralDataCompiledStep generalInfoStep();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    ProducerEServiceTemplateSummaryPage summaryPage();

    default void proceedToSummary() {
        generalInfoStep().saveDraftButton().click();
        waitForActiveStep(1, "Step 2 (Soglie e attributi) did not become active");

        thresholdAndAttributeForm().saveDraftButton().click();
        waitForActiveStep(2, "Step 3 (Specifiche tecniche) did not become active");

        technicalSpecsForm().saveDraftButton().click();
        PollingUtils.pollUntil(
                () -> additionalInfoForm().goToSummaryButton().get(Gettable.FindPolicy.CLICKABLE).isPresent(),
                Boolean::booleanValue,
                "Step 4 (Informazioni aggiuntive) did not show 'Vai al riepilogo'"
        );

        additionalInfoForm().goToSummaryButton().click();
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
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Producer E-Service Template Edit page did not load within the expected time"
        );
    }
}
package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Stepper;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.PurposeTemplateGeneralStepPanel;
import it.pagopa.interop.web.eservice.infrastructure.page.component.PurposeTemplateRiskAnalysisStepPanel;
import it.pagopa.utils.async.PollingUtils;


@Url("${interop.web.base-url}/fruizione/finalita/${purposeId}/${purposeTemplateId}/modifica")
public interface ConsumerPurposeFromTemplateEditPage extends Page {
    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//p[normalize-space()='*Campi obbligatori']")
    Label mandatoryFieldsLabel();

    @XPath(".//*[@data-testid='desktopWizardStepper']")
    Stepper stepper();

    @XPath("//form[@novalidate]")
    PurposeTemplateGeneralStepPanel generalStepPanel();

    @XPath("//form[@novalidate]")
    PurposeTemplateRiskAnalysisStepPanel riskAnalysisStepPanel();


    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Page did not load within the expected time"
        );
    }
}

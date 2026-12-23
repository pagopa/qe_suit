package it.pagopa.interop.web.purpose_template.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Stepper;
import it.pagopa.infrastructure.suit.component.mui.Switch;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateEditLinkedResourcesStep;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateEditRiskAnalysisStep;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.purpose-template}/${templateId}/modifica")
public interface PurposeTemplateCreationPage extends Page {
    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//div[contains(@class, 'MuiStepper-root')]")
    Stepper stepper();

    @XPath(".//h2")
    Label sectionTitle();

    @XPath("//*[@id='purposeTitle']")
    TextField nameField();

    @XPath("//*[@id='purposeDescription']")
    TextField descriptionField();

    @XPath("//*[@id='targetDescription']")
    TextField targetDescriptionField();

    @XPath("//span[span/input[@name='purposeIsFreeOfCharge']]")
    Switch freeOfChargeSwitch();

    @XPath(".//label[.//input[@name='purposeIsFreeOfCharge']]")
    Label freeOfChargeSwitchLabel();

    @XPath("//*[@id='purposeFreeOfChargeReason']")
    TextField freeOfChargeExplanationField();

    @XPath("//*[@id='purposeDailyCalls']")
    TextField dailyCallsField();

    @XPath(".//button[@type='button' and normalize-space()='Indietro']")
    Button backButton();

    @XPath(".//button[@type='submit' and normalize-space()='Salva bozza e prosegui']")
    Button saveDraftAndContinueButton();

    @XPath(".//main")
    PurposeTemplateEditLinkedResourcesStep linkedResourcesStep();

    @XPath(".//main")
    PurposeTemplateEditRiskAnalysisStep riskAnalysisStep();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().read(),
                title -> title.equals("Crea template finalità"),
                "Purpose Template Creation Page is not loaded yet."
        );
    }
}


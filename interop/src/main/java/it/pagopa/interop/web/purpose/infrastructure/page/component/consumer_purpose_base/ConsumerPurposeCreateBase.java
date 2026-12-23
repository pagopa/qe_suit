package it.pagopa.interop.web.purpose.infrastructure.page.component.consumer_purpose_base;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.PurposePreliminaryInformationSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.PurposeTemplateSection;

public interface ConsumerPurposeCreateBase {
    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//p[normalize-space()='*Campi obbligatori']")
    Label mandatoryFieldsLabel();

    @XPath(".//section[.//h2[normalize-space()='Informazioni preliminari']]")
    PurposePreliminaryInformationSection preliminaryInformationSection();

    @XPath(".//section[.//h2[normalize-space()='Compilazione agevolata della finalità']]")
    PurposeTemplateSection purposeTemplateSection();

    @XPath(".//button[normalize-space()='Crea bozza']")
    Button createDraftButton();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();
}

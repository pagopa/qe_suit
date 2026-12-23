package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PurposeTemplateSummaryGeneralInfoAccordion extends Component {

    @XPath(".//div[contains(@class,'MuiAccordionSummary-root') and @role='button']")
    Button header();

    @XPath(".//div[contains(@class,'MuiAccordionSummary-content')]//h6[contains(@class,'MuiTypography-subtitle2')]")
    Label stepNumber();

    @XPath(".//div[contains(@class,'MuiAccordionSummary-content')]//h6[contains(@class,'MuiTypography-h6')]")
    Label title();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//*[self::h2 or self::h3 or self::h4 or self::h5 or self::h6][normalize-space(.)='Descrizione']")
    Label descriptionSectionTitle();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Nome finalità']")
    Label purposeNameLabel();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Nome finalità']/parent::div/following-sibling::div[1]")
    Label purposeNameValue();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Tratta dati personali']")
    Label handlesPersonalDataLabel();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Tratta dati personali']/parent::div/following-sibling::div[1]")
    Label handlesPersonalDataValue();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Descrizione']")
    Label descriptionLabel();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Descrizione']/parent::div/following-sibling::div[1]")
    Label descriptionValue();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='A chi è rivolto']")
    Label targetDescriptionLabel();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='A chi è rivolto']/parent::div/following-sibling::div[1]")
    Label targetDescriptionValue();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//*[self::h2 or self::h3 or self::h4 or self::h5 or self::h6][normalize-space(.)='Stime di carico']")
    Label thresholdSectionTitle();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Il tuo piano suggerito']")
    Label thresholdLabel();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[normalize-space(.)='Il tuo piano suggerito']/parent::div/following-sibling::div[1]")
    Label thresholdValue();

    default String getAriaExpanded() {
        return header().get(FindPolicy.PRESENT)
                .orElseThrow(() -> new IllegalStateException("Header dell'accordion 'Informazioni generali' non trovato"))
                .getAttributes()
                .get("aria-expanded");
    }
}


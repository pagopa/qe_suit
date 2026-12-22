package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

public interface PurposeTemplateSummaryRiskAnalysisAccordion extends Component {

    @XPath(".//div[contains(@class,'MuiAccordionSummary-root') and @role='button' and .//h6[normalize-space(.)='Analisi del rischio']]")
    Button header();

    @XPath(".//div[contains(@class,'MuiAccordionSummary-root') and .//h6[normalize-space(.)='Analisi del rischio']]//h6[contains(@class,'MuiTypography-subtitle2')]")
    Label stepNumber();

    @XPath(".//div[contains(@class,'MuiAccordionSummary-root') and .//h6[normalize-space(.)='Analisi del rischio']]//h6[contains(@class,'MuiTypography-h6')]")
    Label title();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//*[self::h2 or self::h3 or self::h4 or self::h5 or self::h6][contains(normalize-space(.),'Analisi del rischio')]")
    Label riskAnalysisSectionTitle();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//li[contains(@class,'MuiListItem-root')]")
    List<Label> questionItems();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//div[contains(@class,'MuiChip-root')]")
    List<Chip> notEditableChips();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//li//p[contains(normalize-space(.),'Risposta:') or contains(normalize-space(.),'Risposte:')]")
    List<Label> answerBlocks();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//div[contains(@class,'MuiAccordionSummary-root') and @role='button' and .//*[contains(normalize-space(.),'Leggi le annotazioni')]]")
    List<Button> readAnnotationButtons();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//div[contains(@class,'MuiAccordion-root') and .//div[contains(@class,'MuiAccordionSummary-root')]//*[contains(normalize-space(.),'Leggi le annotazioni')]]//div[contains(@class,'MuiAccordionDetails-root')]//*[contains(normalize-space(.),'Annotazioni fornite dal creatore')]")
    List<Label> annotationSectionTitles();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//div[contains(@class,'MuiAccordion-root') and .//div[contains(@class,'MuiAccordionSummary-root')]//*[contains(normalize-space(.),'Leggi le annotazioni')]]//div[contains(@class,'MuiAccordionDetails-root')]")
    List<Label> annotationDetailsContainers();

    default String getAriaExpanded() {
        return header().get(FindPolicy.PRESENT)
                .orElseThrow(() -> new IllegalStateException("Header dell'accordion 'Analisi del rischio' non trovato"))
                .getAttributes()
                .get("aria-expanded");
    }

    default void expandAndAwait() {
        if (!"true".equals(getAriaExpanded())) {
            header().click();
            PollingUtils.pollUntil(
                    this::getAriaExpanded,
                    "true"::equals,
                    "L'accordion 'Analisi del rischio' non si è espanso"
            );
        }
    }
}


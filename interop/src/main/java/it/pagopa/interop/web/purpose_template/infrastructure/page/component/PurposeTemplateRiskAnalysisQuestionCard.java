package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;

public interface PurposeTemplateRiskAnalysisQuestionCard extends Component {

    @XPath(".//*[self::h6 or self::p][contains(@class, 'MuiTypography-')][1]")
    Label questionText();

    @XPath(".//*[contains(@class, 'MuiChip-root') and contains(., 'Non modificabile')]")
    Chip notEditableChip();

    @XPath(".//p[contains(normalize-space(), 'Risposta:') or contains(normalize-space(), 'Risposte:')]")
    Label answerSectionText();

    @XPath(".//*[self::button or @role='button'][contains(normalize-space(), 'Leggi le annotazioni')]")
    Button readAnnotationsButton();

    @XPath(".//*[normalize-space()='Annotazioni fornite dal creatore']")
    Label annotationTitle();

    @XPath(".//*[normalize-space()='Annotazioni fornite dal creatore']/following-sibling::*[1]")
    Label annotationText();
}


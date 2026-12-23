package it.pagopa.interop.web.purpose.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PurposeTemplateRiskAnalysisQuestionItem extends Component {

    @XPath(".//p[1]")
    Label questionText();

    @XPath(".//div[contains(@class,'MuiChip-root')]")
    Chip notEditableChip();

    @XPath(".//*[starts-with(normalize-space(),'Risposta:') or starts-with(normalize-space(),'Risposte:')]")
    Label answerSection();

    @XPath(".//button[contains(.,'Leggi le annotazioni')]")
    Button readAnnotationButton();

    @XPath(".//*[normalize-space()='Annotazioni fornite dal creatore']")
    Label annotationTitle();
}


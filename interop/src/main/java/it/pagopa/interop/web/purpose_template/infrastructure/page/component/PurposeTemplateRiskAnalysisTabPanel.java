package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;

import java.util.List;

public interface PurposeTemplateRiskAnalysisTabPanel extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//ul[contains(@class, 'MuiList-root')]/section[contains(@class, 'MuiPaper-root') and .//p[contains(normalize-space(), 'Risposta:') or contains(normalize-space(), 'Risposte:')]]")
    List<PurposeTemplateRiskAnalysisQuestionCard> questionCards();
}


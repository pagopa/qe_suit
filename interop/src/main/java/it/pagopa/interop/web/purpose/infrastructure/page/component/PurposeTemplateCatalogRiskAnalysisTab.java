package it.pagopa.interop.web.purpose.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;

import java.util.List;

public interface PurposeTemplateCatalogRiskAnalysisTab extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//ul[contains(@class,'MuiList-root')]//li[contains(@class,'MuiListItem-root')]")
    List<PurposeTemplateRiskAnalysisQuestionItem> questionItems();
}


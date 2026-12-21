package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Card;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PurposeTemplateThresholdSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body')]")
    Label sectionDescription();

    SuggestedPlanCard suggestedPlanCard();

    @XPath(".//*[contains(@class, 'MuiCard-root')]")
    interface SuggestedPlanCard extends Card {

        @XPath(".//span[contains(@class, 'MuiCardHeader-title')]")
        Label cardTitle();

        @XPath(".//span[contains(@class, 'MuiCardHeader-subheader')]")
        Label cardSubtitle();

        @XPath(".//h4")
        Label dailyCallsValue();
    }
}


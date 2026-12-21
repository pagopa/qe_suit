package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PurposeTemplateLinkedResourcesSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body')]")
    Label sectionDescription();

    @XPath(".//button[contains(normalize-space(), 'Visualizza gli e-service e i template collegati')]")
    Button viewLinkedResourcesButton();
}


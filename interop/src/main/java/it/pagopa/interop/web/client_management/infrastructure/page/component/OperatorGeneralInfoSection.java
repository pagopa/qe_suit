package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

@XPath(".//section[contains(@class, 'MuiPaper-root') and .//h2]")
public interface OperatorGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[not(./span)]")
    Label productRoleLabel();

    @XPath(".//p[./span]/span")
    Label productRoleValue();

    @XPath(".//button[contains(@class, 'MuiLink-button')]")
    Button operatorKeysLinkButton();
}

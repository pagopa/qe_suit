package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

@XPath(".//section[.//h2[normalize-space()='Admin API']]")
public interface ClientAdminSection extends Component {

    @XPath(".//h2")
    Label title();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')]")
    Label description();

    @XPath(".//button[normalize-space()='Seleziona admin']")
    Button selectAdminButton();
}

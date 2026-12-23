package it.pagopa.interop.web.organization_profile.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Switch;
import it.pagopa.infrastructure.suit.component.mui.TextField;

/** Secondo step "Delega all'erogazione". */
public interface DelegationCreateSecondStep extends Component {

    @XPath(".//h2")
    Label title();

    @XPath(".//label[contains(@class, 'MuiFormControlLabel-root') and .//input[@name='isEserviceToBeCreated']]")
    Switch eServiceToBeCreatedSwitch();

    @XPath(".//div[contains(@class, 'MuiInputBase-root') and .//legend/span[starts-with(normalize-space(), \"Nome dell'e-service\")]]//input")
    TextField eServiceNameInput();
}

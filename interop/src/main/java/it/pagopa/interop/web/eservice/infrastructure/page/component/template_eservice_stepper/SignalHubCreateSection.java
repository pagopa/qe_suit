package it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Switch;

@XPath(".//div[contains(@class, 'MuiPaper-root') and .//h2[normalize-space()='Signal Hub']]")
public interface SignalHubCreateSection extends Component {

    @XPath(".//h2")
    Label title();

    @XPath(".//*[@id='isSignalHubEnabled-label']/span[1]")
    Label switchPrimaryLabel();

    @XPath(".//*[@id='isSignalHubEnabled-label']/p")
    Label switchDescription();

    @XPath(".//*[@id='isSignalHubEnabled-label']//a")
    Link pushNotificationsLink();

    @XPath(".//input[@name='isSignalHubEnabled']/ancestor::span[contains(@class, 'MuiSwitch-root')][1]")
    Switch signalHubSwitch();
}


package it.pagopa.ndc.web.infrastructure.suit.component.navigationbar;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import java.util.List;

public interface NavBarItem extends Component, Clickable {

    @XPath(".//a")
    Label title();

    @XPath(".//a")
    Link link();

    @XPath(".//ul//a")
    List<Link> subItems();

}

package it.pagopa.ndc.web.infrastructure.suit.component.navigationbar;

import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import java.util.List;


public interface NavBarItem extends Component, Clickable {

    Label title();

    List<Link> subItems();

}

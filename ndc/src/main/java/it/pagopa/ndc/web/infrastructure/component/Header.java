package it.pagopa.ndc.web.infrastructure.component;

import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.ndc.web.infrastructure.component.header.utilitybar.UtilityBar;

public interface Header extends Component {

    UtilityBar topBar();

    Label title();

    Label subtitle();

}

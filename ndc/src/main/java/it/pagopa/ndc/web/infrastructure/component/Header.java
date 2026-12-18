package it.pagopa.ndc.web.infrastructure.component;

import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;

public interface Header extends Component {

    UtilityBar topBar();

    Label title();

    Label subtitle();

}

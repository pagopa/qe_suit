package it.pagopa.ndc.web.infrastructure.suit.component;

import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

public interface FooterSection extends Component {

    Label title();

    List<Link> links();
}

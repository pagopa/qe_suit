package it.pagopa.ndc.web.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

public interface FooterMenu extends Component {

    @XPath("./preceding-sibling::h3[1]")
    Label title();

    @XPath(".//ul[contains(concat(' ', normalize-space(@class), ' '), ' oxy-slide-menu_list ')]/li/a")
    List<Link> links();
}

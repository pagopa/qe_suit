package it.pagopa.ndc.web.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

@XPath("//div[contains(concat(' ', normalize-space(@class), ' '), ' ist-container ')][.//div[contains(concat(' ', normalize-space(@class), ' '), ' ftr-btm-bx-lbl ')]]")
public interface ProjectInformationSection extends Component {

    @XPath(".//div[contains(concat(' ', normalize-space(@class), ' '), ' ftr-btm-bx-lbl ')]")
    List<Partner> partners();

    interface Partner extends Component {

        @XPath(".//h3")
        Label title();

        @XPath(".//a")
        Link link();
    }
}

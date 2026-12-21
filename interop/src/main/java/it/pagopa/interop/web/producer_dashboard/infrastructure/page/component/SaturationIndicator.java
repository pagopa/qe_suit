package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;

import java.util.List;

/** P7/P10/D4/D9: visible saturation percentage and its associated graphical indicator. */
public interface SaturationIndicator extends Component {

    @XPath(".//*[contains(normalize-space(text()), '%')]")
    Label percentage();

    @XPath(".//*[local-name()='svg']")
    Component chart();

    @XPath(".//*[local-name()='svg']//*[local-name()='path']")
    List<Component> chartSegments();
}

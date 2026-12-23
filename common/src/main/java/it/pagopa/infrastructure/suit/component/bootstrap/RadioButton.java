package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

@XPath(".//label[preceding-sibling::input[@type='radio']]")
public interface RadioButton extends Component, Clickable, Readable<String> {

    default String getLabel() {
        return read();
    }
}

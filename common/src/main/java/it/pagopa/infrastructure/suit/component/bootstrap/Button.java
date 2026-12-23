package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

@XPath(".//button")
public interface Button extends Component, Clickable, Readable<String> {

    default boolean isDisabled() {
        return get()
                .map(element -> element.getAttributes().containsKey("disabled"))
                .orElse(true);
    }
}

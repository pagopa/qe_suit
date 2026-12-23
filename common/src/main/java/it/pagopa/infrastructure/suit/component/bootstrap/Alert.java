package it.pagopa.infrastructure.suit.component.bootstrap;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;

@XPath(".//div[contains(concat(' ', normalize-space(@class), ' '), ' alert ')]")
public interface Alert extends Component {

    @XPath(".")
    Label message();

    default boolean isSuccess() {
        return get()
                .map(element -> element.getClasses().contains("alert-success"))
                .orElse(false);
    }
}

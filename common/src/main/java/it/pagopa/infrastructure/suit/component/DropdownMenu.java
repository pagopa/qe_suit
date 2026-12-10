package it.pagopa.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.model.WebPresentationElement;

import java.util.List;

public interface DropdownMenu extends Component {

    @XPath(".//li[contains(@class, 'MuiListItem-root')]")
    interface MenuListItem extends Checkbox {
        default String getMenuText() {
            return this.description().read();
        }
    }
}

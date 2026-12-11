package it.pagopa.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;

import java.util.List;

public interface DropdownMenu extends Component {

    @XPath(".//li[contains(@class, 'MuiListItem-root')]")
    List<MenuListItem> items();

    interface MenuListItem extends Checkbox {
        default String getMenuText() {
            return this.description().read();
        }
    }

    default void checkItem(String value) {
        for (MenuListItem item : items()) {
            if (item.getMenuText().equals(value)) {
                item.check();
            }
        }
    }
}

package it.pagopa.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;

import java.util.List;

public interface DropdownMenu extends Component {

    @XPath(".//li[contains(@class, 'MuiListItem-root') or (contains(@class, 'MuiButtonBase-root') and not(@value))]")
    List<MenuListItem> items();

    interface MenuListItem extends Checkbox {

        @XPath(".//span[contains(@class,'MuiTypography-body1') and @title]")
        Label itemMainLabel();

        @XPath(".//span[contains(@class,'MuiTypography-caption') and @title]")
        Label itemSubLabel();

        @XPath(".//span[contains(@class, 'MuiCheckbox-root')]")
        Checkbox checkbox();

        @Override
        default boolean isChecked() {
            return checkbox().isChecked();
        }

        default String getMenuText() {
            return this.description().read();
        }
    }

    default void checkItem(String value) {
        for (MenuListItem item : items()) {
            String actualValue = item.get().get().getText();
            if (actualValue.equalsIgnoreCase(value) ||
                    actualValue.split("\n")[0].equalsIgnoreCase(value)) {
                item.check();
            }
        }
    }
}

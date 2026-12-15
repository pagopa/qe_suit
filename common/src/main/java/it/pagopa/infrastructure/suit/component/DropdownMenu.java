package it.pagopa.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;

import java.util.List;

public interface DropdownMenu extends Component {

    @XPath(".//li[contains(@class, 'MuiListItem-root')]")
    List<MenuListItem> items();

    interface MenuListItem extends Checkbox {

        @XPath(".//span[contains(@class,'MuiTypography-body1') and @title]")
        Label itemMainLabel();

        @XPath(".//span[contains(@class,'MuiTypography-caption') and @title]")
        Label itemSubLabel();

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

    default void assertItemExists(String mainLabel, String subLabel) {
        boolean found = false;
        for (MenuListItem item : items()) {
            if (compareTruncatedValueWithFullValue(item.itemMainLabel().read(), mainLabel) &&
                    compareTruncatedValueWithFullValue(item.itemSubLabel().read(), subLabel)) {
                found = true;
                break;
            }
        }
        if (!found) {
            throw new AssertionError("Item with main label '" + mainLabel + "' and sub label '" + subLabel + "' not found");
        }
    }

    default boolean compareTruncatedValueWithFullValue(String truncatedValue, String fullValue) {
        String ellipsis = "...";
        if (!truncatedValue.endsWith(ellipsis)) {
            return truncatedValue.equalsIgnoreCase(fullValue);
        }
        return fullValue.toLowerCase().startsWith(
                truncatedValue.substring(0, truncatedValue.length() - ellipsis.length()).toLowerCase()
        );
    }
}

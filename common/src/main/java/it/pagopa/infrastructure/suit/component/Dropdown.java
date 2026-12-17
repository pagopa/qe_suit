package it.pagopa.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.domain.Component;
import org.openqa.selenium.ElementNotInteractableException;

import java.util.List;


public interface Dropdown extends Component, Writable<String>, Readable<String> {

    @XPath("./ancestor-or-self::div[contains(@class,'MuiFormControl-root')]//label")
    Label label();

    @XPath("./ancestor-or-self::div[contains(@class,'MuiFormControl-root')]//*[contains(@class, 'MuiIconButton-root') or contains(@class, 'MuiSelect-select')]")
    Button openButton();

    @XPath("//div[contains(@class,'MuiPopper-root') or contains(@class,'MuiPopover-paper')]")
    DropdownMenu menu();

    @XPath("//div[contains(@class,'MuiPopper-root')]")
    List<DropdownMenu> menus();

    default String getLabelText() {
        return this.label().read();
    }

    default void fill(String value) {
        if (value == null || value.isEmpty()) {
            cleanAndAssert();
        } else {
            cleanAndWriteAndAssert(value);
        }
    }

    default void fill(Object value) {
        if (value != null) {
            cleanAndWriteAndAssert(value.toString());
        }  else {
            cleanAndAssert();
        }
    }

    default void selectOption(String value) {
        try {
            // Dropdown con input testuale
            this.write("");
            this.fill(value);
            this.menu().items().get(0).click();

        } catch (ElementNotInteractableException e) {
            // Dropdown con valori predefiniti
            this.openButton().click();
            this.menu().items().stream()
                    .filter(item -> value != null && value.equalsIgnoreCase(item.get().get().getText()))
                    .findFirst()
                    .orElseThrow(() -> e)
                    .click();
        }
    }

    default void selectOption(int dropdownMenuNumber, String value) {
        this.fill(value);
        this.menus().get(dropdownMenuNumber - 1).items().get(0).click();
    }

    default void assertItemExists(String mainLabel, String subLabel) {
        assertItemExists(1, mainLabel, subLabel);
    }

    default void assertItemExists(int dropdownMenuNumber, String mainLabel, String subLabel) {
        boolean found = false;
        List<DropdownMenu.MenuListItem> items = this.menus().get(dropdownMenuNumber - 1).items();
        for (DropdownMenu.MenuListItem item : items) {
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
        if (truncatedValue == null) return false;
        if (!truncatedValue.endsWith(ellipsis)) {
            return truncatedValue.equalsIgnoreCase(fullValue);
        }
        return fullValue.toLowerCase().startsWith(
                truncatedValue.substring(0, truncatedValue.length() - ellipsis.length()).toLowerCase()
        );
    }
}

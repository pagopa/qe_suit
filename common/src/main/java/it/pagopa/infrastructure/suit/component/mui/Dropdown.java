package it.pagopa.infrastructure.suit.component.mui;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;


public interface Dropdown extends Component, Writable<String>, Readable<String> {

    @XPath("./ancestor-or-self::div[contains(@class,'MuiFormControl-root')]//label")
    Label label();

    @XPath("./ancestor-or-self::div[contains(@class,'MuiFormControl-root')]//button[contains(@class, 'MuiIconButton-root')]")
    Button openButton();

    @XPath("//div[contains(@class,'MuiPopper-root')]")
    DropdownMenu menu();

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
        this.fill(value);
        this.menu().items().get(0).click();
    }
}

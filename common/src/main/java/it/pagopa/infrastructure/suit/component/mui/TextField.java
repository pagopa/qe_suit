package it.pagopa.infrastructure.suit.component.mui;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.pagopa.infrastructure.suit.component.base.FormHelperText;
import it.pagopa.infrastructure.suit.component.base.Label;

import java.util.List;

public interface TextField extends Component, Writable<String>, Readable<String> {
    String ERROR_CLASS = "Mui-error";

    /**
     * In caso di errore di un TextField l'helper text sono due, uno per l'errore (con classe Mui-error) e l'altro per la descrizione.
     */
    @XPath(".//following::*[self::span or self::p][contains(@class, 'MuiFormHelperText-root')]")
    FormHelperText helperText();

    @XPath("./ancestor-or-self::div[contains(@class,'MuiTextField-root') or contains(@class,'MuiFormControl-root')][1]//label")
    Label label();

    default String getErrorMessage(String labelId) {
        return helperText().getAll()
                .orElse(List.of()).stream()
                .filter(we -> we.getClasses().contains(ERROR_CLASS))
                .filter(we -> labelId.equals(we.getAttributes().get("id")))
                .findFirst()
                .map(WebPresentationElement::getText)
                .orElse("");
    }

    default String getLabelText() {
        return this.label().read();
    }

    default String getHelperText(String labelId) {
        return helperText().getAll()
                .orElse(List.of()).stream()
                .filter(we -> !we.getClasses().contains(ERROR_CLASS))
                .filter(we -> labelId.equals(we.getAttributes().get("id")))
                .findFirst()
                .map(WebPresentationElement::getText)
                .orElse("");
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
}

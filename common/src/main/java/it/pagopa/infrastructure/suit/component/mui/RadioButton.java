package it.pagopa.infrastructure.suit.component.mui;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.utils.async.PollingUtils;

import java.time.Duration;

@XPath(".//label[.//input[@type='radio']]")
public interface RadioButton extends Component {
    String MUI_ACTIVE_CLASS = "Mui-checked";
    String MUI_DISABLED_CLASS = "Mui-disabled";

    @XPath(".//span[contains(@class, 'MuiRadio-root')]")
    Button radio();

    @XPath(".//span[contains(@class, 'MuiFormControlLabel-label')]")
    Label label();

    default boolean isSelected() {
        return radio().get()
                .map(element -> element.getClasses().contains(MUI_ACTIVE_CLASS))
                .orElseThrow(() -> new IllegalStateException("Radio button not found"));
    }

    default boolean isDisabled() {
        return radio().get()
                .map(element -> element.getClasses().contains(MUI_DISABLED_CLASS))
                .orElseThrow(() -> new IllegalStateException("Radio button not found"));
    }

    default void select() {
        radio().click();
        // un click che arriva prima che la pagina sia pronta va perso: finché il radio non è selezionato si riclicca
        PollingUtils.pollUntil(
                () -> {
                    if (!isSelected()) {
                        radio().click();
                    }
                    return isSelected();
                },
                selected -> selected,
                Duration.ofSeconds(10),
                Duration.ofMillis(500),
                "Radio button " + getLabel() + " is not selected");
    }

    default String getLabel() {
        return label().read();
    }
}

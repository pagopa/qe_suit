package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.utils.async.PollingUtils;

public interface ExitConfirmationDialog extends Component {

    String TITLE = "Vuoi davvero uscire?";
    String DESCRIPTION = "Se esci, i dati inseriti finora andranno persi.";
    String BACK_TO_EDITING_LABEL = "Torna alla compilazione";
    String EXIT_LABEL = "Esci";

    @XPath(".//*[contains(@class, 'MuiDialogTitle-root')]")
    Label title();

    @XPath(".//*[contains(@class, 'MuiDialogContent-root')]")
    Label description();

    @XPath(".//*[contains(@class, 'MuiDialogActions-root')]//button[contains(@class, 'MuiButton-outlined')]")
    Button backToEditingButton();

    @XPath(".//*[contains(@class, 'MuiDialogActions-root')]//button[contains(@class, 'MuiButton-contained')]")
    Button exitButton();

    default void awaitOpened() {
        PollingUtils.pollUntil(
                () -> exists(FindPolicy.VISIBLE),
                visible -> visible,
                "Exit confirmation dialog did not open"
        );
    }

    default void awaitClosed() {
        PollingUtils.pollUntil(
                () -> exists(FindPolicy.VISIBLE),
                visible -> !visible,
                "Exit confirmation dialog did not close"
        );
    }

    @Override
    default void assertLoaded() {
        title().readAndAssert(TITLE);
        description().readAndAssert(DESCRIPTION);
        backToEditingButton().readAndAssert(BACK_TO_EDITING_LABEL);
        exitButton().readAndAssert(EXIT_LABEL);
    }
}

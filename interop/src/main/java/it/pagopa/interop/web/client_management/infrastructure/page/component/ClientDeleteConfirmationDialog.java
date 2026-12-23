package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Dialog;
import it.pagopa.infrastructure.suit.component.Label;

@XPath("//*[contains(@class, 'MuiDialog-paper')]")
public interface ClientDeleteConfirmationDialog extends Dialog {

    @XPath(".//*[contains(@class, 'MuiDialogTitle-root')]")
    Label title();

    @XPath(".//*[contains(@class, 'MuiDialogContent-root')]")
    Label description();

    @XPath(".//button[normalize-space()='Annulla']")
    Button cancelButton();
}

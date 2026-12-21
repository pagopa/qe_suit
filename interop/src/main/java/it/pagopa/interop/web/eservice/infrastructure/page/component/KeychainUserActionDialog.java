package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Dialog;
import it.pagopa.infrastructure.suit.component.base.Label;

/**
 * Modale di conferma per le azioni sull'utente nella pagina di dettaglio utente portachiavi.
 */
@XPath("//*[contains(@class, 'MuiDialog-paper')]")
public interface KeychainUserActionDialog extends Dialog {

    @XPath(".//*[contains(@class, 'MuiDialogTitle-root')]")
    Label title();

    @XPath(".//*[contains(@class, 'MuiDialogContent-root')]")
    Label description();

    @XPath(".//button[normalize-space()='Annulla']")
    Button cancelButton();

    @XPath(".//button[normalize-space()='Conferma']")
    Button confirmButton();
}


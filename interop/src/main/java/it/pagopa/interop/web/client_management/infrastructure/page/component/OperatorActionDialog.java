package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Dialog;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;

@XPath("//*[contains(@class, 'MuiDialog-paper')]")
public interface OperatorActionDialog extends Dialog {

    @XPath(".//*[contains(@class, 'MuiDialogTitle-root')]")
    Label title();

    @XPath(".//*[contains(@class, 'MuiDialogContent-root')]")
    Label description();

    @XPath(".//*[contains(@class, 'MuiDialogContent-root')]//a")
    Link guideLink();

    @XPath(".//*[contains(@class, 'MuiDialogActions-root')]//button[contains(@class, 'MuiButton-outlined')]")
    Button cancelButton();

    @XPath(".//*[contains(@class, 'MuiDialogActions-root')]//button[contains(@class, 'MuiButton-contained')]")
    Button confirmButton();
}

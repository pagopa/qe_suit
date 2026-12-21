package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PublishEServiceDialog extends Component {

    @XPath(".//*[contains(@class, 'MuiDialogTitle-root')]")
    Label title();

    @XPath(".//*[contains(@class, 'MuiDialogContent-root')]")
    Label description();

    @XPath(".//*[contains(@class, 'MuiDialogActions-root')]//button[contains(@class, 'MuiButton-outlined')]")
    Button cancelButton();

    @XPath(".//*[contains(@class, 'MuiDialogActions-root')]//button[contains(@class, 'MuiButton-contained')]")
    Button confirmButton();
}


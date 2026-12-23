package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.TextField;

@XPath("//div[contains(@class, 'MuiDrawer-root') and @role='presentation' and not(@aria-hidden='true')]")
public interface ClientUpdateMetadataDrawer extends Component {

    @XPath(".//button[@aria-label='Chiudi il drawer']")
    Button closeButton();

    @XPath(".//h6[contains(@class, 'MuiTypography-h6')]")
    Label title();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')]")
    Label description();

    @XPath(".//input[@id='name']")
    TextField nameInput();

    @XPath(".//textarea[@id='description']")
    TextField descriptionInput();

    @XPath(".//button[normalize-space()='Salva modifiche']")
    Button saveChangesButton();
}

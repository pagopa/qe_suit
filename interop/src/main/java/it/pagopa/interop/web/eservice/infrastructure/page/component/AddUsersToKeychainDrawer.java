package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.TextField;

import java.util.List;

/**
 * Drawer laterale per la selezione e aggiunta di membri a un portachiavi/client.
 */
@XPath("//div[contains(@class, 'MuiDrawer-root') and @role='presentation' and not(@aria-hidden='true')]")
public interface AddUsersToKeychainDrawer extends Component {

    @XPath(".//button[@aria-label='Chiudi il drawer']")
    Button closeButton();

    @XPath(".//h6[contains(@class, 'MuiTypography-h6')]")
    Label title();

    @XPath(".//div[contains(@class, 'MuiAutocomplete-root')]//input[@role='combobox']")
    TextField selectedUsersInput();

    @XPath(".//div[contains(@class, 'MuiAutocomplete-root')]//button[contains(@class, 'MuiAutocomplete-popupIndicator')]")
    Button popupButton();

    @XPath("//ul[@role='listbox']/li[@role='option']")
    List<Button> userOptions();

    @XPath(".//div[contains(@class, 'MuiAlert-root') and @role='alert']")
    Alert adminInfoAlert();

    @XPath(".//button[contains(@class, 'MuiButton-root') and contains(@class, 'MuiButton-contained')]")
    Button confirmAddButton();
}

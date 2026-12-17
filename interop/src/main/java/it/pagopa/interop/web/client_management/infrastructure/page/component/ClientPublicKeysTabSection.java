package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.TextField;

public interface ClientPublicKeysTabSection extends Component {

    @XPath(".//h6[contains(@class, 'MuiTypography-h6')]")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')]")
    Label sectionDescription();

    @XPath(".//button[normalize-space()='Aggiungi']")
    Button addPublicKeyButton();

    @XPath(".//div[contains(@class, 'MuiAutocomplete-root')]//input[@role='combobox']")
    TextField userFilterInput();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table publicKeysTable();
}

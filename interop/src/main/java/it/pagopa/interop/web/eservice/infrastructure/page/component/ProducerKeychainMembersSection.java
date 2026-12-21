package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Table;

import java.util.List;

/**
 * Sezione gestione membri nella pagina di creazione portachiavi/client,
 * ancorata semanticamente alla tabella utenti e al pulsante di apertura drawer.
 */
public interface ProducerKeychainMembersSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')]")
    Label sectionDescription();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table usersTable();

    @XPath(".//*[@role='alert']")
    Alert emptyUsersAlert();

    @XPath(".//button[contains(@class, 'MuiButton-root') and contains(@class, 'MuiButton-contained') and not(ancestor::table)]")
    Button addMemberButton();

    @XPath(".//table[contains(@class, 'MuiTable-root')]//tbody//button")
    List<Button> removeMemberButtons();
}


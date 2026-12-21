package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TableRow;
import it.pagopa.utils.async.PollingUtils;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.util.List;

/**
 * Sezione del tab "Membri del portachiavi" nella pagina di dettaglio portachiavi erogatore.
 */
public interface KeychainMembersTabSection extends Component {

    @XPath(".//button[normalize-space()='Aggiungi']")
    Button addMemberButton();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table membersTable();

    @XPath(".//table[contains(@class, 'MuiTable-root')]//tbody[contains(@class, 'MuiTableBody-root')]//tr[contains(@class, 'MuiTableRow-root')]")
    List<KeychainMemberRow> memberRows();

    @XPath("//ul[@role='menu']//li[contains(@class, 'MuiMenuItem-root') and normalize-space()='Rimuovi dal portachiavi']")
    Button removeFromKeychainMenuItem();

    @XPath("//ul[@role='menu']//li[contains(@class, 'MuiMenuItem-root') and normalize-space()='Elimina']")
    Button deleteMenuItem();

    @XPath("//ul[@role='menu']")
    Writable<String> openActionMenu();

    @XPath(".//tr[contains(@class, 'MuiTableRow-root')]")
    interface KeychainMemberRow extends TableRow {

        @XPath(".//a[normalize-space()='Visualizza']")
        Link inspectLink();

        @XPath(".//button[@aria-label='Apri menù delle azioni']")
        Button actionMenuButton();
    }

    default void closeActionMenu() {
        openActionMenu().write(Keys.ESCAPE.toString());
        PollingUtils.pollUntil(
                () -> !deleteMenuItem().exists(Gettable.FindPolicy.VISIBLE)
                        && !removeFromKeychainMenuItem().exists(Gettable.FindPolicy.VISIBLE),
                Boolean::booleanValue,
                Duration.ofSeconds(5),
                Duration.ofMillis(250),
                "Action menu did not close after pressing Escape"
        );
    }
}


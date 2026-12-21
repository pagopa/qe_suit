package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Menu;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TableRow;
import it.pagopa.utils.async.PollingUtils;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.util.List;

public interface ClientMembersTabSection extends Component {

    @XPath(".//h6[contains(@class, 'MuiTypography-h6')]")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')]")
    Label sectionDescription();

    @XPath(".//button[normalize-space()='Aggiungi']")
    Button addMemberButton();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table membersTable();

    @XPath(".//table[contains(@class, 'MuiTable-root')]//tbody[contains(@class, 'MuiTableBody-root')]//tr[contains(@class, 'MuiTableRow-root')]")
    List<ClientMemberRow> memberRows();

    @XPath("//ul[@role='menu']")
    Menu actionMenu();

    @XPath("//ul[@role='menu']")
    Writable<String> openActionMenu();

    default void closeActionMenu() {
        openActionMenu().write(Keys.ESCAPE.toString());
        PollingUtils.pollUntil(
                () -> !actionMenu().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                Duration.ofSeconds(5),
                Duration.ofMillis(250),
                "Action menu did not close after pressing Escape"
        );
    }

    @XPath(".//tr[contains(@class, 'MuiTableRow-root')]")
    interface ClientMemberRow extends TableRow {

        @XPath(".//a[normalize-space()='Visualizza']")
        Link inspectLink();

        @XPath(".//button[@aria-label='Apri menù delle azioni']")
        Button actionMenuButton();
    }
}

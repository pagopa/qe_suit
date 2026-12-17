package it.pagopa.interop.web.client_management.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Writable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.PageSize;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.TableRow;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientDeleteConfirmationDialog;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Url("${interop.web.base-url}/gestione-client/api-e-service")
public interface MyEServiceApiClientPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label description();

    @XPath(".//button[normalize-space()='Crea nuovo']")
    Button createNewButton();

    @XPath(".//input[@name='q']")
    TextField nameFilterInput();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table clientsTable();

    @XPath(".//table[contains(@class, 'MuiTable-root')]//tbody[contains(@class, 'MuiTableBody-root')]//tr[contains(@class, 'MuiTableRow-root')]")
    List<ClientRow> clientRows();

    PageSize rowsPerPageSelector();

    @XPath(".//nav[@aria-label='pagination navigation']")
    Pagination pagination();

    @XPath("//ul[@role='menu']//li[contains(@class, 'MuiMenuItem-root') and normalize-space()='Elimina']")
    Button deleteMenuItem();

    @XPath("//ul[@role='menu']")
    Writable<String> openActionMenu();

    ClientDeleteConfirmationDialog deleteConfirmationDialog();

    @XPath(".//tr[contains(@class, 'MuiTableRow-root')]")
    interface ClientRow extends TableRow {

        @XPath(".//a[normalize-space()='Visualizza']")
        Link inspectLink();

        @XPath(".//button[contains(@class, 'MuiIconButton-root') and @aria-label]")
        Button actionMenuButton();
    }

    default Optional<ClientRow> findVisibleClientRowByName(String clientName) {
        Objects.requireNonNull(clientName, "clientName must not be null");
        return clientRows().stream()
                .filter(row -> !row.cells().isEmpty()
                        && clientName.equals(row.cells().get(0).read().trim()))
                .findFirst();
    }

    default Optional<ClientRow> findClientRowByName(String clientName) {
        Objects.requireNonNull(clientName, "clientName must not be null");
        Optional<ClientRow> visibleRow = findVisibleClientRowByName(clientName);
        if (visibleRow.isPresent()) {
            return visibleRow;
        }

        nameFilterInput().fill(clientName);
        nameFilterInput().write(Keys.ENTER.toString());

        try {
            return PollingUtils.pollUntil(
                    () -> findVisibleClientRowByName(clientName),
                    Optional::isPresent,
                    Duration.ofSeconds(15),
                    Duration.ofMillis(500),
                    "Consumer client row '%s' not found after filtering".formatted(clientName)
            );
        } catch (IllegalStateException ignored) {
            return Optional.empty();
        }
    }

    default void closeActionMenu() {
        openActionMenu().write(Keys.ESCAPE.toString());
        PollingUtils.pollUntil(
                () -> !deleteMenuItem().exists(Gettable.FindPolicy.VISIBLE),
                Boolean::booleanValue,
                Duration.ofSeconds(5),
                Duration.ofMillis(250),
                "Action menu did not close after pressing Escape"
        );
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = title().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "My EService Api Client page did not load within the expected time"
        );
    }
}

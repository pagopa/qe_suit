package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.TableRow;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.client.application.ClientUseCase;
import it.pagopa.interop.common.client.domain.Client;
import it.pagopa.interop.common.client.domain.ClientKind;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.ClientRef;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRef;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.client_management.infrastructure.page.MyEServiceApiClientPage;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientDeleteConfirmationDialog;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        },
        properties = {
                "channel.web.browser=chrome",
                "channel.web.headless=true"
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerClientListPageContractTest {

    private static final Tenant TENANT = Tenant.COMUNE_DI_MILANO;

    private static final List<String> EXPECTED_BREADCRUMBS = List.of(
            "Gestione dei client",
            "Client e-service"
    );
    private static final String EXPECTED_TITLE = "I miei client e-service";
    private static final String EXPECTED_DESCRIPTION =
            "Crea e gestisci i client e-service che ti permettono di accedere alle API degli e-service "
                    + "per cui hai una richiesta di fruizione e una finalità attiva.";
    private static final String EXPECTED_CREATE_BUTTON = "Crea nuovo";

    private static final String EXPECTED_NAME_FILTER_LABEL = "Cerca per nome";
    private static final String EXPECTED_CLIENT_COLUMN_HEADER = "Client";

    private static final String EXPECTED_INSPECT_ACTION = "Visualizza";
    private static final String EXPECTED_INSPECT_HREF_PREFIX = "/ui/it/gestione-client/api-e-service/";
    private static final String EXPECTED_ACTION_MENU_ARIA_LABEL = "Apri menù delle azioni";
    private static final String EXPECTED_DELETE_ACTION = "Elimina";

    private static final String EXPECTED_DELETE_DIALOG_TITLE = "Conferma cancellazione client";
    private static final String EXPECTED_DELETE_DIALOG_DESCRIPTION =
            "Cliccando \"conferma\", questo client sarà cancellato. Tutte le chiavi contenute saranno eliminate "
                    + "e non saranno più utilizzabili per accedere agli e-service";
    private static final String EXPECTED_CANCEL_BUTTON = "Annulla";
    private static final String EXPECTED_CONFIRM_BUTTON = "Conferma";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final ClientUseCase clientUseCase;
    private final AuthSession authSession;

    private final Queue<ClientRef> createdClients = new ConcurrentLinkedQueue<>();

    @AfterEach
    void cleanUpCreatedClients() {
        List<Throwable> cleanupFailures = new ArrayList<>();
        ClientRef ref;
        while ((ref = createdClients.poll()) != null) {
            try (AuthSession.Snapshot ignored = authSession.snapshot()) {
                interopJourney
                        .switchChannel(Channel.BFF)
                        .withConsumer(TENANT, UserRole.ADMIN);
                clientUseCase.deleteClient(ref);
            } catch (Throwable throwable) {
                cleanupFailures.add(throwable);
            }
        }
        if (!cleanupFailures.isEmpty()) {
            RuntimeException aggregated = new RuntimeException("Failed to clean up created consumer client(s)");
            cleanupFailures.forEach(aggregated::addSuppressed);
            throw aggregated;
        }
    }

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> consumerClientListPageContract() {
        User admin = User.getTenantAdmin(TENANT);
        Client createdClient = createPreconditionConsumerClient(admin);

        return webContractValidator
                .as(admin, TENANT)
                .on(MyEServiceApiClientPage.class)
                .tests(Stream.of(contractScenario(createdClient)));
    }

    private Client createPreconditionConsumerClient(User admin) {
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            Client createdClient = interopJourney
                    .switchChannel(Channel.BFF)
                    .withConsumer(TENANT, UserRole.ADMIN)
                    .createClient(clientConfig -> clientConfig
                            .name(RandomUtils.randomAlphanumericName("client"))
                            .description("Descrizione del client di test")
                            .kind(ClientKind.CONSUMER)
                            .users(UserRef.of(admin, TENANT))
                    )
                    .get(Client.class);
            createdClients.add(ClientRef.of(createdClient.getId()));
            return createdClient;
        }
    }

    private WebScenario<MyEServiceApiClientPage> contractScenario(Client createdClient) {
        return new WebScenario<>(
                "Consumer client list page shows expected header, filters, table, pagination, row actions and delete dialog",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    assertHeaderAndBreadcrumbs(softly, page);
                    assertFiltersAndTableStructure(softly, page);
                    assertPaginationControls(softly, page);
                    assertCreatedClientRowAndDeleteDialog(softly, page, createdClient);
                })
        );
    }

    private void assertHeaderAndBreadcrumbs(SoftAssertions softly, MyEServiceApiClientPage page) {
        WebNavigationAssertions.isActionLinkAbsent("Torna alla lista dei client", softly);

        page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
        softly.assertThat(page.breadcrumbs().exists(FindPolicy.VISIBLE))
                .as("Breadcrumbs container should be visible")
                .isTrue();
        softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("Breadcrumbs should be present and in the correct order")
                .containsExactlyElementsOf(EXPECTED_BREADCRUMBS);

        softly.assertThat(page.title().exists(FindPolicy.VISIBLE))
                .as("Page title should be visible")
                .isTrue();
        softly.assertThat(page.title().read())
                .as("Page title copy")
                .isEqualTo(EXPECTED_TITLE);

        softly.assertThat(page.description().exists(FindPolicy.VISIBLE))
                .as("Page description should be visible")
                .isTrue();
        softly.assertThat(page.description().read())
                .as("Page description copy")
                .isEqualTo(EXPECTED_DESCRIPTION);

        softly.assertThat(page.createNewButton().exists(FindPolicy.PRESENT))
                .as("Create new button should be present")
                .isTrue();
        softly.assertThat(page.createNewButton().exists(FindPolicy.VISIBLE))
                .as("Create new button should be visible")
                .isTrue();
        softly.assertThat(page.createNewButton().isDisabled())
                .as("Create new button should be enabled")
                .isFalse();
        softly.assertThat(page.createNewButton().read())
                .as("Create new button label")
                .isEqualTo(EXPECTED_CREATE_BUTTON);
    }

    private void assertFiltersAndTableStructure(SoftAssertions softly, MyEServiceApiClientPage page) {
        var nameFilterElement = page.nameFilterInput().get(FindPolicy.VISIBLE);
        softly.assertThat(nameFilterElement)
                .as("Name filter input should be visible")
                .isPresent();
        nameFilterElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Name filter input should be enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(page.nameFilterInput().getLabelText())
                .as("Name filter label")
                .isEqualTo(EXPECTED_NAME_FILTER_LABEL);
        softly.assertThat(page.nameFilterInput().read())
                .as("Name filter initial value")
                .isEmpty();

        softly.assertThat(page.clientsTable().get().isPresent())
                .as("Clients table should be present")
                .isTrue();

        TableRow header = page.clientsTable().tHead().rows().get(0);
        softly.assertThat(header.cellComponents())
                .as("Clients table header should have 2 columns for CONSUMER clients")
                .hasSize(2);
        softly.assertThat(header.cellComponents().get(0).read())
                .as("Client column header")
                .isEqualTo(EXPECTED_CLIENT_COLUMN_HEADER);
        if (header.cellComponents().size() > 1) {
            softly.assertThat(
                            header.cellComponents().get(1).get(FindPolicy.PRESENT)
                                    .map(WebPresentationElement::getText)
                                    .orElse("")
                    )
                    .as("Actions column header should be empty")
                    .isEmpty();
        }
    }

    private void assertPaginationControls(SoftAssertions softly, MyEServiceApiClientPage page) {
        List<Integer> sizeValues = page.rowsPerPageSelector().getSizeValues();
        softly.assertThat(sizeValues.size())
                .as("Rows per page selector should have more than one option")
                .isGreaterThan(1);
        int initialSize = page.rowsPerPageSelector().getSelectedSize();
        softly.assertThat(initialSize)
                .as("Rows per page should be initialized to the lowest value")
                .isEqualTo(sizeValues.get(0));

        int nextSize = sizeValues.get(1);
        boolean initialPaginationExists = page.pagination().exists();
        int initialRowCount = page.clientsTable().tBody().rows().size();

        page.rowsPerPageSelector().setSize(nextSize);
        int updatedRowCount = PollingUtils.pollUntil(
                () -> page.clientsTable().tBody().rows().size(),
                updated -> {
                    if (initialPaginationExists) {
                        return updated > initialRowCount;
                    }
                    return page.rowsPerPageSelector().get()
                            .map(el -> el.getText().trim())
                            .filter(text -> !text.isEmpty())
                            .map(Integer::parseInt)
                            .map(size -> size == nextSize)
                            .orElse(false);
                },
                Duration.ofSeconds(20),
                Duration.ofMillis(500),
                "Records affected by new pagination size have not been rendered yet"
        );

        page.rowsPerPageSelector().setSize(initialSize);
        PollingUtils.pollUntil(
                () -> page.clientsTable().tBody().rows().size(),
                updated -> updated == initialRowCount,
                Duration.ofSeconds(20),
                Duration.ofMillis(500),
                "Pagination size did not revert to initial value"
        );

        if (updatedRowCount > initialRowCount) {
            PollingUtils.pollUntil(
                    () -> page.pagination().exists(),
                    Boolean::booleanValue,
                    Duration.ofSeconds(20),
                    Duration.ofSeconds(1),
                    "Pagination has not been rendered yet after restoring initial page size"
            );
            softly.assertThat(page.pagination().exists())
                    .as("Pagination should be displayed when more rows than the first page are available")
                    .isTrue();
        } else {
            softly.assertThat(page.pagination().exists())
                    .as("Pagination should not be required when all %s rows fit into a single page of %s elements",
                            updatedRowCount, initialRowCount)
                    .isFalse();
        }
    }

    private void assertCreatedClientRowAndDeleteDialog(
            SoftAssertions softly,
            MyEServiceApiClientPage page,
            Client createdClient
    ) {
        Optional<MyEServiceApiClientPage.ClientRow> createdRowOpt =
                page.findClientRowByName(createdClient.getName());
        softly.assertThat(createdRowOpt)
                .as("Created consumer client '%s' should be present in table", createdClient.getName())
                .isPresent();

        createdRowOpt.ifPresent(createdRow -> {
            softly.assertThat(createdRow.inspectLink().exists(FindPolicy.VISIBLE))
                    .as("Inspect link should be visible for created client")
                    .isTrue();
            createdRow.inspectLink().get(FindPolicy.VISIBLE).ifPresent(element -> {
                softly.assertThat(element.getClasses())
                        .as("Inspect link should not have disabled class")
                        .doesNotContain(Button.DISABLED_CLASS);
                softly.assertThat(element.getAttributes())
                        .as("Inspect link should not be disabled")
                        .doesNotContainKey("disabled");
                softly.assertThat(element.getAttributes().get("aria-disabled"))
                        .as("Inspect link aria-disabled should not be true")
                        .isNotEqualTo("true");
            });
            softly.assertThat(createdRow.inspectLink().read())
                    .as("Inspect link label")
                    .isEqualTo(EXPECTED_INSPECT_ACTION);
            softly.assertThat(createdRow.inspectLink().getHref())
                    .as("Inspect link href")
                    .endsWith(EXPECTED_INSPECT_HREF_PREFIX + createdClient.getId());

            softly.assertThat(createdRow.actionMenuButton().exists(FindPolicy.VISIBLE))
                    .as("Action menu button should be visible for created client")
                    .isTrue();
            softly.assertThat(createdRow.actionMenuButton().isDisabled())
                    .as("Action menu button should be enabled for created client")
                    .isFalse();
            String actionMenuAriaLabel = createdRow.actionMenuButton().get(FindPolicy.VISIBLE)
                    .map(el -> el.getAttributes().get("aria-label"))
                    .orElse(null);
            softly.assertThat(actionMenuAriaLabel)
                    .as("Action menu button aria-label")
                    .isEqualTo(EXPECTED_ACTION_MENU_ARIA_LABEL);

            createdRow.actionMenuButton().click();
            PollingUtils.pollUntil(
                    () -> page.deleteMenuItem().exists(FindPolicy.VISIBLE),
                    Boolean::booleanValue,
                    Duration.ofSeconds(10),
                    Duration.ofMillis(250),
                    "Delete menu item did not appear after clicking action menu button"
            );

            softly.assertThat(page.deleteMenuItem().exists(FindPolicy.VISIBLE))
                    .as("Delete menu item should be visible when row action menu is opened")
                    .isTrue();
            softly.assertThat(page.deleteMenuItem().isDisabled())
                    .as("Delete menu item should be enabled")
                    .isFalse();
            softly.assertThat(page.deleteMenuItem().read())
                    .as("Delete menu item label")
                    .isEqualTo(EXPECTED_DELETE_ACTION);

            page.deleteMenuItem().click();
            ClientDeleteConfirmationDialog dialog = page.deleteConfirmationDialog();
            PollingUtils.pollUntil(
                    () -> dialog.exists(FindPolicy.VISIBLE),
                    Boolean::booleanValue,
                    Duration.ofSeconds(10),
                    Duration.ofMillis(250),
                    "ClientDeleteConfirmationDialog did not open after clicking 'Elimina'"
            );

            try {
                softly.assertThat(dialog.exists(FindPolicy.VISIBLE))
                        .as("Delete confirmation dialog should be visible")
                        .isTrue();

                softly.assertThat(dialog.title().exists(FindPolicy.VISIBLE))
                        .as("Delete dialog title should be visible")
                        .isTrue();
                softly.assertThat(dialog.title().read())
                        .as("Delete dialog title copy")
                        .isEqualTo(EXPECTED_DELETE_DIALOG_TITLE);

                softly.assertThat(dialog.description().exists(FindPolicy.VISIBLE))
                        .as("Delete dialog description should be visible")
                        .isTrue();
                softly.assertThat(dialog.description().read())
                        .as("Delete dialog description copy")
                        .isEqualTo(EXPECTED_DELETE_DIALOG_DESCRIPTION);

                softly.assertThat(dialog.cancelButton().exists(FindPolicy.VISIBLE))
                        .as("Delete dialog cancel button should be visible")
                        .isTrue();
                softly.assertThat(dialog.cancelButton().isDisabled())
                        .as("Delete dialog cancel button should be enabled")
                        .isFalse();
                softly.assertThat(dialog.cancelButton().read())
                        .as("Delete dialog cancel button copy")
                        .isEqualTo(EXPECTED_CANCEL_BUTTON);

                softly.assertThat(dialog.confirmBtn().exists(FindPolicy.VISIBLE))
                        .as("Delete dialog confirm button should be visible")
                        .isTrue();
                softly.assertThat(dialog.confirmBtn().isDisabled())
                        .as("Delete dialog confirm button should be enabled")
                        .isFalse();
                softly.assertThat(dialog.confirmBtn().read())
                        .as("Delete dialog confirm button copy")
                        .isEqualTo(EXPECTED_CONFIRM_BUTTON);
            } finally {
                dialog.cancelButton().click();
                PollingUtils.pollUntil(
                        () -> !dialog.exists(FindPolicy.VISIBLE),
                        Boolean::booleanValue,
                        Duration.ofSeconds(10),
                        Duration.ofMillis(250),
                        "ClientDeleteConfirmationDialog did not close after clicking 'Annulla'"
                );
            }

            softly.assertThat(dialog.exists(FindPolicy.VISIBLE))
                    .as("Delete confirmation dialog should be closed after clicking 'Annulla'")
                    .isFalse();
        });
    }
}


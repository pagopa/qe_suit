package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.TableCell;
import it.pagopa.infrastructure.suit.component.TableRow;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.producer_keychain.application.ProducerKeychainFactory;
import it.pagopa.interop.common.producer_keychain.application.ProducerKeychainUseCase;
import it.pagopa.interop.common.producer_keychain.application.command.ProducerKeychainCreationCommand;
import it.pagopa.interop.common.producer_keychain.domain.ProducerKeychain;
import it.pagopa.interop.common.producer_keychain.domain.ProducerKeychainRef;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerKeychainDetailsPage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.*;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DurationUtils;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome", "channel.web.headless=false"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerKeychainDetailsPageContractTest {

    private static final Tenant TENANT = Tenant.COMUNE_DI_MILANO;

    private static final String BACK_TO_KEYCHAINS_LABEL = "Torna ai tuoi portachiavi";
    private static final String CURRENT_BREADCRUMB_LABEL = "Gestisci portachiavi";
    private static final List<String> EXPECTED_BREADCRUMBS = List.of(
            "Erogazione", "Portachiavi erogatore", CURRENT_BREADCRUMB_LABEL
    );
    private static final String EDIT_BUTTON_LABEL = "Modifica nome e descrizione";
    private static final String DELETE_BUTTON_LABEL = "Elimina";
    private static final String ADD_BUTTON_LABEL = "Aggiungi";

    private static final String MEMBERS_TAB_LABEL = "Membri del portachiavi";
    private static final String PUBLIC_KEYS_TAB_LABEL = "Chiavi pubbliche";

    private static final List<String> EXPECTED_MEMBERS_TABLE_HEADERS = List.of("Nome e cognome", "");
    private static final String INSPECT_ACTION_LABEL = "Visualizza";
    private static final String REMOVE_FROM_KEYCHAIN_ACTION_LABEL = "Rimuovi dal portachiavi";

    private static final String USERS_DRAWER_TITLE = "Aggiungi membri al portachiavi";
    private static final String USERS_DRAWER_INPUT_LABEL = "Utenti selezionati";
    private static final String USERS_DRAWER_ADMIN_ALERT_TEXT =
            "Se vuoi caricare chiavi pubbliche per questo portachiavi, aggiungi anche te stesso";

    private static final String USER_FILTER_LABEL = "Cerca per utente";
    private static final List<String> EXPECTED_PUBLIC_KEYS_TABLE_HEADERS = List.of(
            "Chiave", "Caricata da", "Data di creazione", ""
    );
    private static final String EMPTY_PUBLIC_KEYS_TABLE_MESSAGE = "La ricerca corrente non ha prodotto risultati";

    private static final String KEY_DRAWER_TITLE = "Inserisci nuova chiave pubblica";
    private static final String KEY_DRAWER_GUIDE_LINK_LABEL = "Leggi la guida.";
    private static final String KEY_NAME_MAX_LENGTH = "60";
    private static final String KEY_DRAWER_INSERT_BUTTON_LABEL = "Inserisci";
    private static final String REQUIRED_FIELD_ERROR = "Campo richiesto";
    private static final String KEY_NAME_MIN_LENGTH_ERROR = "Questo campo deve contenere almeno 5 caratteri";
    private static final String SAVE_CHANGES_BUTTON_LABEL = "Salva modifiche";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final ProducerKeychainFactory producerKeychainFactory;
    private final ProducerKeychainUseCase producerKeychainUseCase;
    private final AuthSession authSession;

    private final Queue<ProducerKeychainRef> createdKeychains = new ConcurrentLinkedQueue<>();

    @AfterEach
    void cleanUpCreatedKeychains() {
        List<Throwable> cleanupFailures = new ArrayList<>();
        ProducerKeychainRef ref;
        while ((ref = createdKeychains.poll()) != null) {
            try (AuthSession.Snapshot ignored = authSession.snapshot()) {
                interopJourney
                        .switchChannel(Channel.BFF)
                        .withProducer(TENANT, UserRole.ADMIN);
                producerKeychainUseCase.deleteProducerKeychain(ref);
            } catch (Throwable throwable) {
                cleanupFailures.add(throwable);
            }
        }
        if (!cleanupFailures.isEmpty()) {
            RuntimeException aggregated = new RuntimeException("Failed to clean up created producer keychain(s)");
            cleanupFailures.forEach(aggregated::addSuppressed);
            throw aggregated;
        }
    }

    /**
     * Verifica il contratto tecnico UI della pagina di dettaglio portachiavi erogatore
     * ({@code /erogazione/portachiavi/:keychainId}) in un unico {@link WebScenario}, dopo aver
     * predisposto un portachiavi erogatore via BFF con l'utente amministratore corrente.
     */
    @TestFactory
    @DisplayName("Producer keychain details page UI contract")
    Stream<DynamicTest> producerKeychainDetailsPageContract() {
        User adminUser = User.getTenantAdmin(TENANT);
        ProducerKeychain createdKeychain = createPreconditionKeychain(adminUser);

        return webContractValidator
                .as(adminUser, TENANT)
                .on(ProducerKeychainDetailsPage.class, createdKeychain.getId().toString())
                .tests(Stream.of(producerKeychainDetailsScenario(createdKeychain, adminUser)));
    }

    private ProducerKeychain createPreconditionKeychain(User adminUser) {
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            interopJourney.switchChannel(Channel.BFF);
            ProducerKeychainCreationCommand command = producerKeychainFactory.creationCommand(
                    List.of(adminUser.getUserId())
            );
            ProducerKeychain createdKeychain = interopJourney
                    .withProducer(TENANT, UserRole.ADMIN)
                    .createProducerKeychain(command)
                    .get(ProducerKeychain.class);
            createdKeychains.add(createdKeychain.getRef());
            return createdKeychain;
        }
    }

    private WebScenario<ProducerKeychainDetailsPage> producerKeychainDetailsScenario(
            ProducerKeychain createdKeychain,
            User adminUser
    ) {
        return new WebScenario<>(
                "Producer keychain details page shows expected header, tabs, members, public keys and drawers",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    assertHeaderAndBreadcrumbs(softly, page, createdKeychain);
                    assertOptionMenu(softly, page, createdKeychain);
                    assertEditNameAndDescription(softly,page);
                    assertTabsInitialState(softly, page);
                    assertMembersTabAndDrawer(softly, page, createdKeychain, adminUser);
                    assertPublicKeysTabAndDrawer(softly, page);
                })
        );
    }

    private void assertHeaderAndBreadcrumbs(
            SoftAssertions softly,
            ProducerKeychainDetailsPage page,
            ProducerKeychain createdKeychain
    ) {
        var backLinkElement = page.backToKeychainsLink().get(FindPolicy.VISIBLE);
        softly.assertThat(backLinkElement)
                .as("HDR-01: Back link 'Torna ai tuoi portachiavi' visible")
                .isPresent();
        backLinkElement.ifPresent(element -> {
            softly.assertThat(element.getClasses())
                    .as("HDR-01: Back link must not have Mui-disabled class")
                    .doesNotContain(Button.DISABLED_CLASS);
            softly.assertThat(element.getAttributes())
                    .as("HDR-01: Back link must not be disabled")
                    .doesNotContainKey("disabled");
        });
        softly.assertThat(page.backToKeychainsLink().read())
                .as("HDR-01: Back link text")
                .isEqualTo(BACK_TO_KEYCHAINS_LABEL);

        softly.assertThat(page.breadcrumbs().exists(FindPolicy.VISIBLE))
                .as("HDR-02: Breadcrumbs visible")
                .isTrue();
        softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("HDR-02: Breadcrumb items in exact order")
                .containsExactlyElementsOf(EXPECTED_BREADCRUMBS);
        softly.assertThat(page.breadcrumbs().links())
                .as("HDR-03: First two breadcrumb items are links")
                .hasSize(2);
        softly.assertThat(page.breadcrumbs().getLastItemText())
                .as("HDR-03: Current breadcrumb item")
                .isEqualTo(CURRENT_BREADCRUMB_LABEL);

        softly.assertThat(page.pageTitle().exists(FindPolicy.VISIBLE))
                .as("HDR-04: Page title h1 visible")
                .isTrue();
        softly.assertThat(page.pageTitle().read())
                .as("HDR-04: Page title matches created keychain name")
                .isEqualTo(createdKeychain.getName());
    }


    private void assertOptionMenu(
            SoftAssertions softly,
            ProducerKeychainDetailsPage page,
            ProducerKeychain createdKeychain
    ) {
        softly.assertThat(page.optionMenu().exists(FindPolicy.VISIBLE))
                .as("HDR-05: generic menu button visible")
                .isTrue();
        softly.assertThat(page.optionMenu().isDisabled())
                .as("HDR-05: generic menu button enabled")
                .isFalse();

        page.optionMenu().click();          // click to open menu
        softly.assertThat(page.editNameAndDescriptionButton().exists(FindPolicy.VISIBLE))
                .as("HDR-06: Edit name and description button visible")
                .isTrue();
        softly.assertThat(page.editNameAndDescriptionButton().isDisabled())
                .as("HDR-06: Edit name and description button enabled")
                .isFalse();
        softly.assertThat(page.editNameAndDescriptionButton().read())
                .as("HDR-06: Edit name and description button label")
                .isEqualTo(EDIT_BUTTON_LABEL);

        softly.assertThat(page.deleteKeychainButton().exists(FindPolicy.VISIBLE))
                .as("HDR-07: Delete keychain button visible")
                .isTrue();
        softly.assertThat(page.deleteKeychainButton().isDisabled())
                .as("HDR-07: Delete keychain button enabled")
                .isFalse();
        softly.assertThat(page.deleteKeychainButton().read())
                .as("HDR-07: Delete keychain button label")
                .isEqualTo(DELETE_BUTTON_LABEL);
    }

    private void assertEditNameAndDescription(
            SoftAssertions softly,
            ProducerKeychainDetailsPage page
    ) {
        page.editNameAndDescriptionButton().click();        // click to open drawer

        ProducerKeychainEditNameAndDescriptionSection editNameAndDescriptionSection = page.keychainEditNameAndDescriptionSection();

        softly.assertThat(editNameAndDescriptionSection.title().exists(FindPolicy.VISIBLE))
                .as("ProducerKeychainEditNameAndDescriptionSection title visible")
                .isTrue();

        softly.assertThat(editNameAndDescriptionSection.description().exists(FindPolicy.VISIBLE))
                .as("ProducerKeychainEditNameAndDescriptionSection description visible")
                .isTrue();

        PollingUtils.pollUntil(
                () -> editNameAndDescriptionSection.closeDrawer().exists(FindPolicy.VISIBLE),
                visible -> visible,
                Duration.ofSeconds(30),
                Duration.ofSeconds(5),
                "ProducerKeychainEditNameAndDescriptionSection close drawer button did not become visible"
        );

        softly.assertThat(editNameAndDescriptionSection.closeDrawer().exists(FindPolicy.VISIBLE))
                .as("ProducerKeychainEditNameAndDescriptionSection close drawer button visible")
                .isTrue();
        softly.assertThat(editNameAndDescriptionSection.closeDrawer().isDisabled())
                .as("ProducerKeychainEditNameAndDescriptionSection close drawer button enabled")
                .isFalse();

        softly.assertThat(editNameAndDescriptionSection.nameInput().exists(FindPolicy.VISIBLE))
                .as("ProducerKeychainEditNameAndDescriptionSection name textfield visible")
                .isTrue();

        softly.assertThat(editNameAndDescriptionSection.descriptionInput().exists(FindPolicy.VISIBLE))
                .as("ProducerKeychainEditNameAndDescriptionSection description textfield visible")
                .isTrue();

        softly.assertThat(editNameAndDescriptionSection.saveChangesButton().exists(FindPolicy.VISIBLE))
                .as("ProducerKeychainEditNameAndDescriptionSection Save changes button visible")
                .isTrue();
        softly.assertThat(editNameAndDescriptionSection.saveChangesButton().isDisabled())
                .as("ProducerKeychainEditNameAndDescriptionSection Save changes button enabled")
                .isFalse();
        softly.assertThat(editNameAndDescriptionSection.saveChangesButton().read())
                .as("ProducerKeychainEditNameAndDescriptionSection Save changes button label")
                .isEqualTo(SAVE_CHANGES_BUTTON_LABEL);

        editNameAndDescriptionSection.saveChangesButton().click();      // close the drawer
    }

    private void assertTabsInitialState(SoftAssertions softly, ProducerKeychainDetailsPage page) {
        softly.assertThat(page.tabs().exists(FindPolicy.VISIBLE))
                .as("TAB-01: Tabs container visible")
                .isTrue();

        List<Tabs.Tab> tabList = page.tabs().tabs();
        softly.assertThat(tabList)
                .as("TAB-01: Two tabs present")
                .hasSize(2);

        if (tabList.size() == 2) {
            Tabs.Tab membersTab = tabList.get(0);
            Tabs.Tab publicKeysTab = tabList.get(1);

            softly.assertThat(membersTab.getLabel())
                    .as("TAB-02: First tab label")
                    .isEqualTo(MEMBERS_TAB_LABEL);
            softly.assertThat(membersTab.isActive())
                    .as("TAB-02: Members tab active initially")
                    .isTrue();

            softly.assertThat(publicKeysTab.getLabel())
                    .as("TAB-03: Second tab label")
                    .isEqualTo(PUBLIC_KEYS_TAB_LABEL);
            softly.assertThat(publicKeysTab.isActive())
                    .as("TAB-03: Public keys tab inactive initially")
                    .isFalse();
        }
    }

    private void assertMembersTabAndDrawer(
            SoftAssertions softly,
            ProducerKeychainDetailsPage page,
            ProducerKeychain createdKeychain,
            User adminUser) {
        KeychainMembersTabSection membersTab = page.membersTab();
        String keychainId = createdKeychain.getId().toString();

        softly.assertThat(membersTab.addMemberButton().exists(FindPolicy.VISIBLE))
                .as("MEM-01: Add member button visible")
                .isTrue();
        softly.assertThat(membersTab.addMemberButton().isDisabled())
                .as("MEM-01: Add member button enabled")
                .isFalse();
        softly.assertThat(membersTab.addMemberButton().read())
                .as("MEM-01: Add member button label")
                .isEqualTo(ADD_BUTTON_LABEL);

        softly.assertThat(membersTab.membersTable().exists(FindPolicy.VISIBLE))
                .as("MEM-02: Members table visible")
                .isTrue();
        softly.assertThat(membersTab.membersTable().getColumnHeaders())
                .as("MEM-02: Members table column headers")
                .containsExactlyElementsOf(EXPECTED_MEMBERS_TABLE_HEADERS);

        List<KeychainMembersTabSection.KeychainMemberRow> rows = membersTab.memberRows();
        softly.assertThat(rows)
                .as("MEM-03: At least one member row (admin) present")
                .isNotEmpty();

        String currentUserId = adminUser.getUserId().toString();
        var currentUserRow = rows.stream()
                .filter(row -> {
                    String href = row.inspectLink().getHref();
                    return href != null && href.contains(currentUserId);
                })
                .findFirst();

        softly.assertThat(currentUserRow)
                .as("MEM-03: Current user (%s) row present in members table", currentUserId)
                .isPresent();

        currentUserRow.ifPresent(adminRow -> {
            softly.assertThat(adminRow.cells().get(0).read())
                    .as("MEM-03: Admin member name not blank")
                    .isNotBlank();

            var inspectLinkElement = adminRow.inspectLink().get(FindPolicy.VISIBLE);
            softly.assertThat(inspectLinkElement)
                    .as("MEM-04: Inspect link visible on member row")
                    .isPresent();
            inspectLinkElement.ifPresent(element -> {
                softly.assertThat(element.getClasses())
                        .as("MEM-04: Inspect link must not have Mui-disabled class")
                        .doesNotContain(Button.DISABLED_CLASS);
                softly.assertThat(element.getAttributes())
                        .as("MEM-04: Inspect link must not be disabled")
                        .doesNotContainKey("disabled");
            });
            softly.assertThat(adminRow.inspectLink().read())
                    .as("MEM-04: Inspect link label")
                    .isEqualTo(INSPECT_ACTION_LABEL);
            softly.assertThat(adminRow.inspectLink().getHref())
                    .as("MEM-04: Inspect link href contains keychainId")
                    .contains(keychainId);

            softly.assertThat(adminRow.actionMenuButton().exists(FindPolicy.VISIBLE))
                    .as("MEM-05: Action menu button visible on member row")
                    .isTrue();
            softly.assertThat(adminRow.actionMenuButton().isDisabled())
                    .as("MEM-05: Action menu button enabled")
                    .isFalse();

            adminRow.actionMenuButton().click();
            try {
                softly.assertThat(membersTab.removeFromKeychainMenuItem().exists(FindPolicy.VISIBLE))
                        .as("MEM-06: 'Rimuovi dal portachiavi' menu item visible")
                        .isTrue();
                softly.assertThat(membersTab.removeFromKeychainMenuItem().read())
                        .as("MEM-06: 'Rimuovi dal portachiavi' menu item label")
                        .isEqualTo(REMOVE_FROM_KEYCHAIN_ACTION_LABEL);

                softly.assertThat(membersTab.deleteMenuItem().exists(FindPolicy.VISIBLE))
                        .as("MEM-06: 'Elimina' menu item visible")
                        .isTrue();
                softly.assertThat(membersTab.deleteMenuItem().read())
                        .as("MEM-06: 'Elimina' menu item label")
                        .isEqualTo(DELETE_BUTTON_LABEL);
            } finally {
                membersTab.closeActionMenu();
            }
        });

        AddUsersToKeychainDrawer drawer = page.addUsersDrawer();
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("MDR-01: Add users drawer closed initially")
                .isFalse();

        membersTab.addMemberButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                visible -> visible,
                "AddUsersToKeychainDrawer did not open after clicking 'Aggiungi'"
        );

        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("MDR-02: Drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("MDR-02: Drawer close button enabled")
                .isFalse();
        softly.assertThat(drawer.title().read())
                .as("MDR-03: Drawer title")
                .isEqualTo(USERS_DRAWER_TITLE);
        softly.assertThat(drawer.selectedUsersInput().getLabelText())
                .as("MDR-04: Drawer autocomplete label")
                .isEqualTo(USERS_DRAWER_INPUT_LABEL);

        var comboboxElement = drawer.selectedUsersInput().get(FindPolicy.VISIBLE);
        softly.assertThat(comboboxElement)
                .as("MDR-05: Drawer autocomplete combobox visible")
                .isPresent();
        comboboxElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("MDR-05: Drawer autocomplete combobox enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.selectedUsersInput().read())
                .as("MDR-05: Drawer autocomplete combobox initially empty")
                .isEmpty();

        softly.assertThat(drawer.adminInfoAlert().exists(FindPolicy.VISIBLE))
                .as("MDR-06: Drawer admin info alert visible")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().isInfo())
                .as("MDR-06: Drawer admin info alert has info severity")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().message().read())
                .as("MDR-06: Drawer admin info alert copy")
                .isEqualTo(USERS_DRAWER_ADMIN_ALERT_TEXT);

        softly.assertThat(drawer.confirmAddButton().exists(FindPolicy.VISIBLE))
                .as("MDR-07: Drawer confirm 'Aggiungi' button visible")
                .isTrue();
        softly.assertThat(drawer.confirmAddButton().isDisabled())
                .as("MDR-07: Drawer confirm 'Aggiungi' button enabled")
                .isFalse();
        softly.assertThat(drawer.confirmAddButton().read())
                .as("MDR-07: Drawer confirm button copy")
                .isEqualTo(ADD_BUTTON_LABEL);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                closed -> closed,
                "AddUsersToKeychainDrawer did not close after clicking close button"
        );
    }

    private void assertPublicKeysTabAndDrawer(SoftAssertions softly, ProducerKeychainDetailsPage page) {
        Tabs.Tab publicKeysTabHeader = page.tabs().tabs().stream()
                .filter(tab -> PUBLIC_KEYS_TAB_LABEL.equals(tab.getLabel()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Tab '%s' not found".formatted(PUBLIC_KEYS_TAB_LABEL)));

        publicKeysTabHeader.click();
        PollingUtils.pollUntil(
                () -> publicKeysTabHeader.isActive()
                        && page.publicKeysTab().publicKeysTable().exists(FindPolicy.VISIBLE),
                active -> active,
                "Public keys tab did not become active"
        );

        KeychainPublicKeysTabSection publicKeysTab = page.publicKeysTab();

        softly.assertThat(publicKeysTab.addPublicKeyButton().exists(FindPolicy.VISIBLE))
                .as("KEY-01: Add public key button visible")
                .isTrue();
        softly.assertThat(publicKeysTab.addPublicKeyButton().isDisabled())
                .as("KEY-01: Add public key button enabled")
                .isFalse();
        softly.assertThat(publicKeysTab.addPublicKeyButton().read())
                .as("KEY-01: Add public key button label")
                .isEqualTo(ADD_BUTTON_LABEL);

        softly.assertThat(publicKeysTab.userFilterInput().getLabelText())
                .as("KEY-02: User filter label")
                .isEqualTo(USER_FILTER_LABEL);
        var userFilterElement = publicKeysTab.userFilterInput().get(FindPolicy.VISIBLE);
        softly.assertThat(userFilterElement)
                .as("KEY-03: User filter input visible")
                .isPresent();
        userFilterElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("KEY-03: User filter input enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(publicKeysTab.userFilterInput().read())
                .as("KEY-03: User filter initial value")
                .isEmpty();

        softly.assertThat(publicKeysTab.publicKeysTable().exists(FindPolicy.VISIBLE))
                .as("KEY-04: Public keys table visible")
                .isTrue();
        softly.assertThat(publicKeysTab.publicKeysTable().getColumnHeaders())
                .as("KEY-04: Public keys table column headers")
                .containsExactlyElementsOf(EXPECTED_PUBLIC_KEYS_TABLE_HEADERS);
        List<TableRow> publicKeyDataRows = publicKeysTab.publicKeysTable().tBody().rows().stream()
                .filter(row -> !isEmptyStateRow(row))
                .toList();
        softly.assertThat(publicKeyDataRows)
                .as("KEY-05: Public keys table initially empty (0 data rows)")
                .isEmpty();

        KeychainAddPublicKeyDrawer drawer = page.addPublicKeyDrawer();
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("KDR-01: Add public key drawer closed initially")
                .isFalse();

        publicKeysTab.addPublicKeyButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                visible -> visible,
                "KeychainAddPublicKeyDrawer did not open after clicking 'Aggiungi'"
        );

        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("KDR-02: Drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("KDR-02: Drawer close button enabled")
                .isFalse();
        softly.assertThat(drawer.title().read())
                .as("KDR-03: Drawer title")
                .isEqualTo(KEY_DRAWER_TITLE);


        softly.assertThat(drawer.guideLink().exists(FindPolicy.VISIBLE))
                .as("KDR-04: Drawer guide link visible")
                .isTrue();
        softly.assertThat(drawer.guideLink().read())
                .as("KDR-04: Drawer guide link text")
                .isEqualTo(KEY_DRAWER_GUIDE_LINK_LABEL);
        softly.assertThat(drawer.guideLink().getHref())
                .as("KDR-04: Drawer guide link href")
                .isNotBlank();

        softly.assertThat(drawer.nameInput().getLabelText())
                .as("KDR-05: Name input label")
                .isNotBlank();
        var nameInputElement = drawer.nameInput().get(FindPolicy.VISIBLE);
        softly.assertThat(nameInputElement)
                .as("KDR-05: Name input visible")
                .isPresent();
        nameInputElement.ifPresent(element -> {
            Map<String, String> attrs = element.getAttributes();
            softly.assertThat(attrs)
                    .as("KDR-05: Name input enabled")
                    .doesNotContainKey("disabled");
            softly.assertThat(attrs.get("maxlength"))
                    .as("KDR-05: Name input maxlength")
                    .isEqualTo(KEY_NAME_MAX_LENGTH);
        });
        softly.assertThat(drawer.nameInput().read())
                .as("KDR-05: Name input initially empty")
                .isEmpty();
        softly.assertThat(drawer.nameInput().getHelperText("name-infoLabel"))
                .as("KDR-05: Name input helper text")
                .isNotBlank();
        softly.assertThat(drawer.nameInput().getErrorMessage("name-error"))
                .as("KDR-05: Name error absent initially")
                .isNullOrEmpty();

        softly.assertThat(drawer.publicKeyInput().getLabelText())
                .as("KDR-06: Public key textarea label")
                .isNotBlank();
        var publicKeyElement = drawer.publicKeyInput().get(FindPolicy.VISIBLE);
        softly.assertThat(publicKeyElement)
                .as("KDR-06: Public key textarea visible")
                .isPresent();
        publicKeyElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("KDR-06: Public key textarea enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.publicKeyInput().read())
                .as("KDR-06: Public key textarea initially empty")
                .isEmpty();
        softly.assertThat(drawer.publicKeyInput().getErrorMessage("key-error"))
                .as("KDR-06: Public key error absent initially")
                .isNullOrEmpty();

        softly.assertThat(drawer.insertButton().exists(FindPolicy.VISIBLE))
                .as("KDR-07: Insert button visible")
                .isTrue();
        softly.assertThat(drawer.insertButton().isDisabled())
                .as("KDR-07: Insert button enabled")
                .isFalse();
        softly.assertThat(drawer.insertButton().read())
                .as("KDR-07: Insert button label")
                .isEqualTo(KEY_DRAWER_INSERT_BUTTON_LABEL);

        drawer.insertButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.nameInput().getErrorMessage("name-error").isBlank()
                        && !drawer.publicKeyInput().getErrorMessage("key-error").isBlank(),
                errorsVisible -> errorsVisible,
                "Required field validation errors did not appear on empty public key submit"
        );
        softly.assertThat(drawer.nameInput().getErrorMessage("name-error"))
                .as("KDR-08: Name required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);
        softly.assertThat(drawer.publicKeyInput().getErrorMessage("key-error"))
                .as("KDR-08: Public key required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);

        drawer.nameInput().cleanAndWriteAndAssert("abcd");
        drawer.insertButton().click();
        PollingUtils.pollUntil(
                () -> KEY_NAME_MIN_LENGTH_ERROR.equals(drawer.nameInput().getErrorMessage("name-error")),
                minLengthErrorVisible -> minLengthErrorVisible,
                "Minimum length validation error did not appear for short key name"
        );
        softly.assertThat(drawer.nameInput().getErrorMessage("name-error"))
                .as("KDR-09: Name minLength validation error (< 5 chars)")
                .isEqualTo(KEY_NAME_MIN_LENGTH_ERROR);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                closed -> closed,
                "KeychainAddPublicKeyDrawer did not close after clicking close button"
        );
    }

    private static boolean isEmptyStateRow(TableRow row) {
        List<TableCell> cells = row.cells();
        if (cells.size() != 1) {
            return false;
        }
        String cellText = cells.get(0).read();
        return cellText != null && EMPTY_PUBLIC_KEYS_TABLE_MESSAGE.equals(cellText.trim());
    }
}
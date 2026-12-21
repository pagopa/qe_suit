package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.mui.Menu;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.Tabs;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.client.domain.Client;
import it.pagopa.interop.common.client.domain.ClientKind;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRef;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.client_management.infrastructure.page.MyInteropApiClientDetailPage;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAddMembersDrawer;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAddPublicKeyDrawer;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAdminSection;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientDeleteConfirmationDialog;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientMembersTabSection;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientPublicKeysTabSection;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientSetAdminDrawer;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientUpdateMetadataDrawer;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebMyInteropApiClientDetailPageContractTest {

    private static final Tenant TENANT = Tenant.COMUNE_DI_MILANO;
    private static final String CLIENT_DESCRIPTION = "Descrizione client interop di test";

    private static final String CURRENT_BREADCRUMB_LABEL = "Gestisci client Interoperabilità";
    private static final List<String> EXPECTED_BREADCRUMBS = List.of(
            "Gestione dei client", "Client Interoperabilità", CURRENT_BREADCRUMB_LABEL
    );
    private static final String SIMULATE_VOUCHER_BUTTON_LABEL = "Simula l'ottenimento del voucher";

    private static final String EDIT_METADATA_MENU_LABEL = "Modifica nome e descrizione";
    private static final String DELETE_MENU_LABEL = "Elimina";
    private static final List<String> EXPECTED_ACTION_MENU_ITEMS = List.of(
            EDIT_METADATA_MENU_LABEL, DELETE_MENU_LABEL
    );

    private static final String UPDATE_DRAWER_TITLE = "Modifica nome e descrizione";
    private static final String UPDATE_DRAWER_DESCRIPTION =
            "Qui puoi aggiornare il nome e la descrizione del client.";
    private static final String NAME_FIELD_LABEL = "Nome del client\u2009*";
    private static final String NAME_FIELD_HELPER_ID = "name-helper-text";
    private static final String NAME_FIELD_HELPER_TEXT = "Min 5 caratteri, max 60 caratteri";
    private static final String DESCRIPTION_FIELD_LABEL = "Descrizione del client\u2009*";
    private static final String DESCRIPTION_FIELD_HELPER_ID = "description-helper-text";
    private static final String DESCRIPTION_FIELD_HELPER_TEXT = "Min 10 caratteri, max 250 caratteri";
    private static final String SAVE_CHANGES_BUTTON_LABEL = "Salva modifiche";

    private static final String DELETE_DIALOG_TITLE = "Conferma cancellazione client";
    private static final String DELETE_DIALOG_DESCRIPTION =
            "Cliccando \"conferma\", questo client sarà cancellato. Tutte le chiavi contenute saranno eliminate e non saranno più utilizzabili per accedere agli e-service";
    private static final String CANCEL_BUTTON_LABEL = "Annulla";
    private static final String CONFIRM_BUTTON_LABEL = "Conferma";

    private static final String ADMIN_SECTION_TITLE = "Admin API";
    private static final String ADMIN_SECTION_DESCRIPTION =
            "Il Client Admin API è un utente appartenente all\u2019ente che ha facoltà di effettuare operazioni di scrittura attraverso il canale machine to machine.";
    private static final String SELECT_ADMIN_BUTTON_LABEL = "Seleziona admin";
    private static final String SET_ADMIN_DRAWER_TITLE = "Seleziona Client Admin API";
    private static final String SET_ADMIN_DRAWER_SUBTITLE =
            "Puoi abilitare un membro del client alla scrittura tramite API nel flusso machine to machine.";
    private static final String ADMIN_FIELD_LABEL = "Client Admin API\u2009*";
    private static final String ADMIN_FIELD_INFO_ID = "selectedAdminId-infoLabel";
    private static final String ADMIN_FIELD_INFO_TEXT = "Puoi scegliere un solo membro per client.";

    private static final String MEMBERS_TAB_LABEL = "Membri del client";
    private static final String PUBLIC_KEYS_TAB_LABEL = "Chiavi pubbliche";

    private static final String MEMBERS_SECTION_TITLE = "Membri del client";
    private static final String MEMBERS_SECTION_DESCRIPTION =
            "I membri appartenenti a questo client compariranno nell\u2019elenco. Se viene nominato un Admin API, ciascun membro potrà effettuare operazioni di scrittura.";
    private static final String ADD_BUTTON_LABEL = "Aggiungi";
    private static final List<String> EXPECTED_MEMBERS_TABLE_HEADERS = List.of("Nome e cognome", "");
    private static final String INSPECT_BUTTON_LABEL = "Visualizza";
    private static final String REMOVE_FROM_CLIENT_MENU_LABEL = "Rimuovi dal client";
    private static final List<String> EXPECTED_MEMBER_ROW_MENU_ITEMS = List.of(
            REMOVE_FROM_CLIENT_MENU_LABEL, DELETE_MENU_LABEL
    );

    private static final String ADD_MEMBERS_DRAWER_TITLE = "Aggiungi membri al client";
    private static final String SELECTED_USERS_INPUT_LABEL = "Utenti selezionati";
    private static final String ADD_MEMBERS_ADMIN_ALERT_TEXT =
            "Se vuoi caricare chiavi pubbliche per questo client, aggiungi anche te stesso al client";

    private static final String PUBLIC_KEYS_SECTION_TITLE = "Chiavi pubbliche";
    private static final String PUBLIC_KEYS_SECTION_DESCRIPTION =
            "Le chiavi pubbliche appartenenti a questo client compariranno nell\u2019elenco.";
    private static final String USER_FILTER_LABEL = "Cerca per utente";
    private static final List<String> EXPECTED_PUBLIC_KEYS_TABLE_HEADERS = List.of(
            "Chiave", "Caricata da", "Data di creazione", ""
    );

    private static final String ADD_PUBLIC_KEY_DRAWER_TITLE = "Inserisci nuova chiave pubblica";
    private static final String ADD_PUBLIC_KEY_DRAWER_DESCRIPTION =
            "Non sai come fare per creare un set di materiale crittografico? Consulta la guida.";
    private static final String KEY_NAME_INPUT_LABEL = "Nome della chiave (richiesto)";
    private static final String KEY_NAME_INFO_ID = "name-infoLabel";
    private static final String KEY_NAME_INFO_TEXT =
            "Ti aiuterà a distinguerla dalle altre. Min. 5 caratteri, max. 60 caratteri";
    private static final String PUBLIC_KEY_INPUT_LABEL = "Chiave pubblica (richiesto)";
    private static final String INSERT_KEY_BUTTON_LABEL = "Inserisci";

    private static final String EMPTY_TABLE_MESSAGE = "La ricerca corrente non ha prodotto risultati";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final AuthSession authSession;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        User admin = User.getTenantAdmin(TENANT);
        Client client = createPreconditionApiClient(admin);
        return webContractValidator
                .as(admin, TENANT)
                .on(MyInteropApiClientDetailPage.class, client.getId().toString())
                .tests(Stream.of(contractScenario(client)));
    }

    private WebScenario<MyInteropApiClientDetailPage> contractScenario(Client createdClient) {
        return new WebScenario<>(
                "My Interop API client detail page shows expected header, action menu, admin section, drawers, dialog and tabs",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    assertHeaderAndBreadcrumbs(softly, page, createdClient);
                    assertActionMenuAndUpdateMetadataDrawer(softly, page, createdClient);
                    assertDeleteConfirmationDialog(softly, page, createdClient);
                    assertAdminSectionAndSetAdminDrawer(softly, page);
                    assertTabsInitialState(softly, page);
                    assertMembersTabAndAddMembersDrawer(softly, page);
                    assertPublicKeysTabAndAddPublicKeyDrawer(softly, page);
                })
        );
    }

    private void assertHeaderAndBreadcrumbs(
            SoftAssertions softly,
            MyInteropApiClientDetailPage page,
            Client createdClient
    ) {
        page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
        WebNavigationAssertions.isActionLinkAbsent("Torna alla lista dei client", softly);
        softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("Breadcrumbs should be present and in the correct order")
                .containsExactlyElementsOf(EXPECTED_BREADCRUMBS);
        softly.assertThat(page.breadcrumbs().links())
                .as("First two breadcrumb items are links")
                .hasSize(2);
        softly.assertThat(page.breadcrumbs().getLastItemText())
                .as("Current breadcrumb item")
                .isEqualTo(CURRENT_BREADCRUMB_LABEL);

        softly.assertThat(page.title().exists(FindPolicy.VISIBLE))
                .as("Page title h1 visible")
                .isTrue();
        softly.assertThat(page.title().read())
                .as("The page title must be correct")
                .isEqualTo(createdClient.getName());

        softly.assertThat(page.description().exists(FindPolicy.VISIBLE))
                .as("Client description visible")
                .isTrue();
        softly.assertThat(page.description().read())
                .as("The page description must be correct")
                .isEqualTo(createdClient.getDescription());

        softly.assertThat(page.simulateVoucherButton().exists(FindPolicy.VISIBLE))
                .as("Simulate voucher button visible")
                .isTrue();
        softly.assertThat(page.simulateVoucherButton().isDisabled())
                .as("Simulate voucher button enabled")
                .isFalse();
        softly.assertThat(page.simulateVoucherButton().read())
                .as("Simulate voucher button copy")
                .isEqualTo(SIMULATE_VOUCHER_BUTTON_LABEL);

        softly.assertThat(page.actionMenuButton().exists(FindPolicy.VISIBLE))
                .as("Action menu button visible")
                .isTrue();
        softly.assertThat(page.actionMenuButton().isDisabled())
                .as("Action menu button enabled")
                .isFalse();
    }

    private void assertActionMenuAndUpdateMetadataDrawer(
            SoftAssertions softly,
            MyInteropApiClientDetailPage page,
            Client createdClient
    ) {
        ClientUpdateMetadataDrawer drawer = page.updateMetadataDrawer();

        page.actionMenuButton().click();
        PollingUtils.pollUntil(
                () -> page.actionMenu().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "Action menu did not open after clicking action menu button"
        );

        List<Menu.MenuListItem> menuItems = page.actionMenu().menuListItems();
        softly.assertThat(menuItems.stream().map(Menu.MenuListItem::getMenuText).map(String::trim).toList())
                .as("Action menu has expected items in order")
                .containsExactlyElementsOf(EXPECTED_ACTION_MENU_ITEMS);

        var editItem = page.actionMenu().find(EDIT_METADATA_MENU_LABEL);
        softly.assertThat(editItem)
                .as("Edit metadata menu item present")
                .isPresent();
        editItem.ifPresent(item -> {
            softly.assertThat(item.exists(FindPolicy.VISIBLE))
                    .as("Edit metadata menu item visible")
                    .isTrue();
            softly.assertThat(item.isDisabled())
                    .as("Edit metadata menu item enabled")
                    .isFalse();
            softly.assertThat(item.getMenuText().trim())
                    .as("Edit metadata menu item copy")
                    .isEqualTo(EDIT_METADATA_MENU_LABEL);
        });

        var deleteItem = page.actionMenu().find(DELETE_MENU_LABEL);
        softly.assertThat(deleteItem)
                .as("Delete menu item present")
                .isPresent();
        deleteItem.ifPresent(item -> {
            softly.assertThat(item.exists(FindPolicy.VISIBLE))
                    .as("Delete menu item visible")
                    .isTrue();
            softly.assertThat(item.isDisabled())
                    .as("Delete menu item enabled")
                    .isFalse();
            softly.assertThat(item.getMenuText().trim())
                    .as("Delete menu item copy")
                    .isEqualTo(DELETE_MENU_LABEL);
        });

        editItem.orElseThrow(() -> new IllegalStateException("Menu item '%s' not found".formatted(EDIT_METADATA_MENU_LABEL)))
                .click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientUpdateMetadataDrawer did not open after clicking 'Modifica nome e descrizione'"
        );

        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Update metadata drawer visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("Update drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("Update drawer close button enabled")
                .isFalse();

        softly.assertThat(drawer.title().exists(FindPolicy.VISIBLE))
                .as("Update drawer title visible")
                .isTrue();
        softly.assertThat(drawer.title().read())
                .as("Update drawer title copy")
                .isEqualTo(UPDATE_DRAWER_TITLE);

        softly.assertThat(drawer.description().exists(FindPolicy.VISIBLE))
                .as("Update drawer description visible")
                .isTrue();
        softly.assertThat(drawer.description().read())
                .as("Update drawer description copy")
                .isEqualTo(UPDATE_DRAWER_DESCRIPTION);

        var nameElement = drawer.nameInput().get(FindPolicy.VISIBLE);
        softly.assertThat(nameElement)
                .as("Name TextField visible")
                .isPresent();
        nameElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Name TextField enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.nameInput().getLabelText())
                .as("Name TextField label")
                .isEqualTo(NAME_FIELD_LABEL);
        softly.assertThat(drawer.nameInput().read())
                .as("Name TextField initial value")
                .isEqualTo(createdClient.getName());
        softly.assertThat(drawer.nameInput().getHelperText(NAME_FIELD_HELPER_ID))
                .as("Name TextField helper text")
                .isEqualTo(NAME_FIELD_HELPER_TEXT);

        var descriptionElement = drawer.descriptionInput().get(FindPolicy.VISIBLE);
        softly.assertThat(descriptionElement)
                .as("Description TextField visible")
                .isPresent();
        descriptionElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Description TextField enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.descriptionInput().getLabelText())
                .as("Description TextField label")
                .isEqualTo(DESCRIPTION_FIELD_LABEL);
        softly.assertThat(drawer.descriptionInput().read())
                .as("Description TextField initial value")
                .isEqualTo(createdClient.getDescription());
        softly.assertThat(drawer.descriptionInput().getHelperText(DESCRIPTION_FIELD_HELPER_ID))
                .as("Description TextField helper text")
                .isEqualTo(DESCRIPTION_FIELD_HELPER_TEXT);

        softly.assertThat(drawer.saveChangesButton().exists(FindPolicy.VISIBLE))
                .as("Save changes button visible")
                .isTrue();
        softly.assertThat(drawer.saveChangesButton().isDisabled())
                .as("Save changes button enabled")
                .isFalse();
        softly.assertThat(drawer.saveChangesButton().read())
                .as("Save changes button copy")
                .isEqualTo(SAVE_CHANGES_BUTTON_LABEL);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientUpdateMetadataDrawer did not close after clicking close button"
        );
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Update drawer no longer visible after closing")
                .isFalse();
        softly.assertThat(page.title().read())
                .as("Client title unchanged after closing drawer without saving")
                .isEqualTo(createdClient.getName());
        softly.assertThat(page.description().read())
                .as("Client description unchanged after closing drawer without saving")
                .isEqualTo(createdClient.getDescription());
    }

    private void assertDeleteConfirmationDialog(
            SoftAssertions softly,
            MyInteropApiClientDetailPage page,
            Client createdClient
    ) {
        page.actionMenuButton().click();
        PollingUtils.pollUntil(
                () -> page.actionMenu().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "Action menu did not re-open before clicking 'Elimina'"
        );

        page.actionMenu().find(DELETE_MENU_LABEL)
                .orElseThrow(() -> new IllegalStateException("Menu item '%s' not found".formatted(DELETE_MENU_LABEL)))
                .click();

        ClientDeleteConfirmationDialog dialog = page.deleteConfirmationDialog();
        PollingUtils.pollUntil(
                () -> dialog.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientDeleteConfirmationDialog did not open after clicking 'Elimina'"
        );

        softly.assertThat(dialog.exists(FindPolicy.VISIBLE))
                .as("Delete confirmation dialog visible")
                .isTrue();

        softly.assertThat(dialog.title().exists(FindPolicy.VISIBLE))
                .as("Delete dialog title visible")
                .isTrue();
        softly.assertThat(dialog.title().read())
                .as("Delete dialog title copy")
                .isEqualTo(DELETE_DIALOG_TITLE);

        softly.assertThat(dialog.description().exists(FindPolicy.VISIBLE))
                .as("Delete dialog description visible")
                .isTrue();
        softly.assertThat(dialog.description().read())
                .as("Delete dialog description copy")
                .isEqualTo(DELETE_DIALOG_DESCRIPTION);

        softly.assertThat(dialog.cancelButton().exists(FindPolicy.VISIBLE))
                .as("Delete dialog cancel button visible")
                .isTrue();
        softly.assertThat(dialog.cancelButton().isDisabled())
                .as("Delete dialog cancel button enabled")
                .isFalse();
        softly.assertThat(dialog.cancelButton().read())
                .as("Delete dialog cancel button copy")
                .isEqualTo(CANCEL_BUTTON_LABEL);

        softly.assertThat(dialog.confirmBtn().exists(FindPolicy.VISIBLE))
                .as("Delete dialog confirm button visible")
                .isTrue();
        softly.assertThat(dialog.confirmBtn().isDisabled())
                .as("Delete dialog confirm button enabled")
                .isFalse();
        softly.assertThat(dialog.confirmBtn().read())
                .as("Delete dialog confirm button copy")
                .isEqualTo(CONFIRM_BUTTON_LABEL);

        dialog.cancelButton().click();
        PollingUtils.pollUntil(
                () -> !dialog.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientDeleteConfirmationDialog did not close after clicking 'Annulla'"
        );
        softly.assertThat(dialog.exists(FindPolicy.VISIBLE))
                .as("Delete dialog closed after clicking 'Annulla'")
                .isFalse();
        softly.assertThat(page.breadcrumbs().getPath())
                .as("Page remains on MyInteropApiClientDetailPage")
                .isEqualTo(MyInteropApiClientDetailPage.EXPECTED_BREADCRUMB_PATH);
        softly.assertThat(page.title().read())
                .as("Client still present on page after canceling deletion")
                .isEqualTo(createdClient.getName());
    }

    private void assertAdminSectionAndSetAdminDrawer(
            SoftAssertions softly,
            MyInteropApiClientDetailPage page
    ) {
        ClientAdminSection adminSection = page.adminSection();

        softly.assertThat(adminSection.exists(FindPolicy.VISIBLE))
                .as("Admin API section visible")
                .isTrue();
        softly.assertThat(adminSection.title().exists(FindPolicy.VISIBLE))
                .as("Admin API section title visible")
                .isTrue();
        softly.assertThat(adminSection.title().read())
                .as("Admin API section title copy")
                .isEqualTo(ADMIN_SECTION_TITLE);
        softly.assertThat(adminSection.description().exists(FindPolicy.VISIBLE))
                .as("Admin API section description visible")
                .isTrue();
        softly.assertThat(adminSection.description().read())
                .as("Admin API section description copy")
                .isEqualTo(ADMIN_SECTION_DESCRIPTION);

        softly.assertThat(adminSection.selectAdminButton().exists(FindPolicy.VISIBLE))
                .as("Select admin button visible")
                .isTrue();
        softly.assertThat(adminSection.selectAdminButton().isDisabled())
                .as("Select admin button enabled")
                .isFalse();
        softly.assertThat(adminSection.selectAdminButton().read())
                .as("Select admin button copy")
                .isEqualTo(SELECT_ADMIN_BUTTON_LABEL);

        ClientSetAdminDrawer drawer = page.setAdminDrawer();
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Set client admin drawer closed initially")
                .isFalse();

        adminSection.selectAdminButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientSetAdminDrawer did not open after clicking 'Seleziona admin'"
        );

        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Set client admin drawer visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("Set client admin drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("Set client admin drawer close button enabled")
                .isFalse();

        softly.assertThat(drawer.title().exists(FindPolicy.VISIBLE))
                .as("Set client admin drawer title visible")
                .isTrue();
        softly.assertThat(drawer.title().read())
                .as("Set client admin drawer title copy")
                .isEqualTo(SET_ADMIN_DRAWER_TITLE);

        softly.assertThat(drawer.subtitle().exists(FindPolicy.VISIBLE))
                .as("Set client admin drawer subtitle visible")
                .isTrue();
        softly.assertThat(drawer.subtitle().read())
                .as("Set client admin drawer subtitle copy")
                .isEqualTo(SET_ADMIN_DRAWER_SUBTITLE);

        var adminInputElement = drawer.adminInput().get(FindPolicy.VISIBLE);
        softly.assertThat(adminInputElement)
                .as("Admin autocomplete TextField visible")
                .isPresent();
        adminInputElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Admin autocomplete TextField enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.adminInput().getLabelText())
                .as("Admin autocomplete TextField label")
                .isEqualTo(ADMIN_FIELD_LABEL);
        softly.assertThat(drawer.adminInput().read())
                .as("Admin autocomplete TextField initial value")
                .isEmpty();
        softly.assertThat(drawer.adminInput().getHelperText(ADMIN_FIELD_INFO_ID))
                .as("Admin autocomplete TextField helper text")
                .isEqualTo(ADMIN_FIELD_INFO_TEXT);

        softly.assertThat(drawer.selectAdminButton().exists(FindPolicy.VISIBLE))
                .as("Confirm select admin button visible")
                .isTrue();
        softly.assertThat(drawer.selectAdminButton().isDisabled())
                .as("Confirm select admin button enabled")
                .isFalse();
        softly.assertThat(drawer.selectAdminButton().read())
                .as("Confirm select admin button copy")
                .isEqualTo(SELECT_ADMIN_BUTTON_LABEL);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientSetAdminDrawer did not close after clicking close button"
        );
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Set client admin drawer closed")
                .isFalse();
        softly.assertThat(adminSection.selectAdminButton().exists(FindPolicy.VISIBLE))
                .as("Select admin button still visible after closing drawer without selecting admin")
                .isTrue();
    }

    private void assertTabsInitialState(SoftAssertions softly, MyInteropApiClientDetailPage page) {
        softly.assertThat(page.tabs().exists(FindPolicy.VISIBLE))
                .as("Tabs container visible")
                .isTrue();

        List<Tabs.Tab> tabList = page.tabs().tabs();
        softly.assertThat(tabList)
                .as("Exactly 2 tabs present")
                .hasSize(2);

        if (tabList.size() == 2) {
            Tabs.Tab membersTab = tabList.get(0);
            Tabs.Tab publicKeysTab = tabList.get(1);

            softly.assertThat(membersTab.getLabel())
                    .as("First tab copy")
                    .isEqualTo(MEMBERS_TAB_LABEL);
            softly.assertThat(membersTab.isActive())
                    .as("First tab initially active")
                    .isTrue();

            softly.assertThat(publicKeysTab.getLabel())
                    .as("Second tab copy")
                    .isEqualTo(PUBLIC_KEYS_TAB_LABEL);
            softly.assertThat(publicKeysTab.isActive())
                    .as("Second tab initially inactive")
                    .isFalse();
        }
    }

    private void assertMembersTabAndAddMembersDrawer(
            SoftAssertions softly,
            MyInteropApiClientDetailPage page
    ) {
        ClientMembersTabSection membersTab = page.membersTab();

        softly.assertThat(membersTab.sectionTitle().exists(FindPolicy.VISIBLE))
                .as("Members section title visible")
                .isTrue();
        softly.assertThat(membersTab.sectionTitle().read())
                .as("Members section title copy")
                .isEqualTo(MEMBERS_SECTION_TITLE);

        softly.assertThat(membersTab.sectionDescription().exists(FindPolicy.VISIBLE))
                .as("Members section description visible")
                .isTrue();
        softly.assertThat(membersTab.sectionDescription().read())
                .as("Members section description copy")
                .isEqualTo(MEMBERS_SECTION_DESCRIPTION);

        softly.assertThat(membersTab.addMemberButton().exists(FindPolicy.VISIBLE))
                .as("Add member button visible")
                .isTrue();
        softly.assertThat(membersTab.addMemberButton().isDisabled())
                .as("Add member button enabled")
                .isFalse();
        softly.assertThat(membersTab.addMemberButton().read())
                .as("Add member button copy")
                .isEqualTo(ADD_BUTTON_LABEL);

        softly.assertThat(membersTab.membersTable().exists(FindPolicy.VISIBLE))
                .as("Members table visible")
                .isTrue();
        softly.assertThat(membersTab.membersTable().getColumnHeaders())
                .as("Members table column headers")
                .containsExactlyElementsOf(EXPECTED_MEMBERS_TABLE_HEADERS);

        PollingUtils.pollUntil(
                () -> {
                    List<List<String>> rows = membersTab.membersTable().readCurrentRows();
                    return !rows.isEmpty() && !rows.get(0).isEmpty() && !rows.get(0).get(0).isBlank();
                },
                Boolean::booleanValue,
                "Members table did not finish loading"
        );

        List<List<String>> allRows = membersTab.membersTable().readCurrentRows();
        List<List<String>> dataRows = allRows.stream()
                .filter(row -> !isEmptyStateRow(row))
                .toList();
        softly.assertThat(dataRows)
                .as("Members table has 1 populated data row")
                .hasSize(1);
        if (!dataRows.isEmpty()) {
            softly.assertThat(dataRows.get(0).get(0))
                    .as("Member row full name cell is populated")
                    .isNotBlank();
        }

        List<ClientMembersTabSection.ClientMemberRow> memberRows = membersTab.memberRows();
        softly.assertThat(memberRows)
                .as("Members table renders 1 member row")
                .hasSize(1);
        if (memberRows.size() == 1) {
            ClientMembersTabSection.ClientMemberRow memberRow = memberRows.get(0);
            softly.assertThat(memberRow.inspectLink().exists(FindPolicy.VISIBLE))
                    .as("Member row inspect button visible")
                    .isTrue();
            softly.assertThat(memberRow.inspectLink().exists(FindPolicy.CLICKABLE))
                    .as("Member row inspect button enabled")
                    .isTrue();
            softly.assertThat(memberRow.inspectLink().read().trim())
                    .as("Member row inspect button copy")
                    .isEqualTo(INSPECT_BUTTON_LABEL);

            softly.assertThat(memberRow.actionMenuButton().exists(FindPolicy.VISIBLE))
                    .as("Member row action menu button visible")
                    .isTrue();
            softly.assertThat(memberRow.actionMenuButton().isDisabled())
                    .as("Member row action menu button enabled")
                    .isFalse();

            memberRow.actionMenuButton().click();
            PollingUtils.pollUntil(
                    () -> membersTab.actionMenu().exists(FindPolicy.VISIBLE),
                    Boolean::booleanValue,
                    "Member row action menu did not open"
            );

            List<Menu.MenuListItem> rowMenuItems = membersTab.actionMenu().menuListItems();
            softly.assertThat(rowMenuItems.stream().map(Menu.MenuListItem::getMenuText).map(String::trim).toList())
                    .as("Member row action menu items in order")
                    .containsExactlyElementsOf(EXPECTED_MEMBER_ROW_MENU_ITEMS);

            for (String expectedLabel : EXPECTED_MEMBER_ROW_MENU_ITEMS) {
                var itemOpt = membersTab.actionMenu().find(expectedLabel);
                softly.assertThat(itemOpt)
                        .as("Member row menu item '%s' present", expectedLabel)
                        .isPresent();
                itemOpt.ifPresent(item -> {
                    softly.assertThat(item.exists(FindPolicy.VISIBLE))
                            .as("Member row menu item '%s' visible", expectedLabel)
                            .isTrue();
                    softly.assertThat(item.isDisabled())
                            .as("Member row menu item '%s' enabled", expectedLabel)
                            .isFalse();
                    softly.assertThat(item.getMenuText().trim())
                            .as("Member row menu item '%s' copy", expectedLabel)
                            .isEqualTo(expectedLabel);
                });
            }

            membersTab.closeActionMenu();
        }

        ClientAddMembersDrawer drawer = page.addMembersDrawer();
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Add members drawer closed initially")
                .isFalse();

        membersTab.addMemberButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientAddMembersDrawer did not open after clicking 'Aggiungi'"
        );

        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("Add members drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("Add members drawer close button enabled")
                .isFalse();

        softly.assertThat(drawer.title().exists(FindPolicy.VISIBLE))
                .as("Add members drawer title visible")
                .isTrue();
        softly.assertThat(drawer.title().read())
                .as("Add members drawer title copy")
                .isEqualTo(ADD_MEMBERS_DRAWER_TITLE);

        var selectedUsersElement = drawer.selectedUsersInput().get(FindPolicy.VISIBLE);
        softly.assertThat(selectedUsersElement)
                .as("Selected users autocomplete TextField visible")
                .isPresent();
        selectedUsersElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Selected users autocomplete TextField enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.selectedUsersInput().getLabelText())
                .as("Selected users autocomplete TextField label")
                .isEqualTo(SELECTED_USERS_INPUT_LABEL);
        softly.assertThat(drawer.selectedUsersInput().read())
                .as("Selected users autocomplete TextField initial value")
                .isEmpty();

        softly.assertThat(drawer.adminInfoAlert().exists(FindPolicy.VISIBLE))
                .as("Admin info alert visible")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().isInfo())
                .as("Admin info alert has info severity")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().message().read())
                .as("Admin info alert copy")
                .isEqualTo(ADD_MEMBERS_ADMIN_ALERT_TEXT);

        softly.assertThat(drawer.confirmAddButton().exists(FindPolicy.VISIBLE))
                .as("Confirm add members button visible")
                .isTrue();
        softly.assertThat(drawer.confirmAddButton().isDisabled())
                .as("Confirm add members button enabled")
                .isFalse();
        softly.assertThat(drawer.confirmAddButton().read())
                .as("Confirm add members button copy")
                .isEqualTo(ADD_BUTTON_LABEL);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientAddMembersDrawer did not close after clicking close button"
        );
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Add members drawer closed")
                .isFalse();
    }

    private void assertPublicKeysTabAndAddPublicKeyDrawer(
            SoftAssertions softly,
            MyInteropApiClientDetailPage page
    ) {
        List<Tabs.Tab> tabList = page.tabs().tabs();
        Tabs.Tab membersTabHeader = tabList.stream()
                .filter(tab -> MEMBERS_TAB_LABEL.equals(tab.getLabel()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Tab '%s' not found".formatted(MEMBERS_TAB_LABEL)));
        Tabs.Tab publicKeysTabHeader = tabList.stream()
                .filter(tab -> PUBLIC_KEYS_TAB_LABEL.equals(tab.getLabel()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Tab '%s' not found".formatted(PUBLIC_KEYS_TAB_LABEL)));

        publicKeysTabHeader.click();
        PollingUtils.pollUntil(
                () -> {
                    if (!publicKeysTabHeader.isActive()
                            || !page.publicKeysTab().publicKeysTable().exists(FindPolicy.VISIBLE)) {
                        return false;
                    }
                    List<List<String>> rows = page.publicKeysTab().publicKeysTable().readCurrentRows();
                    return !rows.isEmpty() && !rows.get(0).isEmpty() && !rows.get(0).get(0).isBlank();
                },
                Boolean::booleanValue,
                "Public keys tab did not finish loading"
        );

        softly.assertThat(publicKeysTabHeader.isActive())
                .as("Public keys tab active after click")
                .isTrue();
        softly.assertThat(membersTabHeader.isActive())
                .as("Members tab inactive after switching to public keys tab")
                .isFalse();

        ClientPublicKeysTabSection publicKeysTab = page.publicKeysTab();

        softly.assertThat(publicKeysTab.sectionTitle().exists(FindPolicy.VISIBLE))
                .as("Public keys section title visible")
                .isTrue();
        softly.assertThat(publicKeysTab.sectionTitle().read())
                .as("Public keys section title copy")
                .isEqualTo(PUBLIC_KEYS_SECTION_TITLE);

        softly.assertThat(publicKeysTab.sectionDescription().exists(FindPolicy.VISIBLE))
                .as("Public keys section description visible")
                .isTrue();
        softly.assertThat(publicKeysTab.sectionDescription().read())
                .as("Public keys section description copy")
                .isEqualTo(PUBLIC_KEYS_SECTION_DESCRIPTION);

        softly.assertThat(publicKeysTab.addPublicKeyButton().exists(FindPolicy.VISIBLE))
                .as("Add public key button visible")
                .isTrue();
        softly.assertThat(publicKeysTab.addPublicKeyButton().isDisabled())
                .as("Add public key button enabled when admin is a client member")
                .isFalse();
        softly.assertThat(publicKeysTab.addPublicKeyButton().read())
                .as("Add public key button copy")
                .isEqualTo(ADD_BUTTON_LABEL);

        var userFilterElement = publicKeysTab.userFilterInput().get(FindPolicy.VISIBLE);
        softly.assertThat(userFilterElement)
                .as("User filter TextField visible")
                .isPresent();
        userFilterElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("User filter TextField enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(publicKeysTab.userFilterInput().getLabelText())
                .as("User filter TextField label")
                .isEqualTo(USER_FILTER_LABEL);
        softly.assertThat(publicKeysTab.userFilterInput().read())
                .as("User filter TextField initial value")
                .isEmpty();

        softly.assertThat(publicKeysTab.publicKeysTable().exists(FindPolicy.VISIBLE))
                .as("Public keys table visible")
                .isTrue();
        softly.assertThat(publicKeysTab.publicKeysTable().getColumnHeaders())
                .as("Public keys table column headers")
                .containsExactlyElementsOf(EXPECTED_PUBLIC_KEYS_TABLE_HEADERS);

        assertEmptyTable(softly, publicKeysTab.publicKeysTable(), "Public keys");

        ClientAddPublicKeyDrawer drawer = page.addPublicKeyDrawer();
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Add public key drawer closed initially")
                .isFalse();

        publicKeysTab.addPublicKeyButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientAddPublicKeyDrawer did not open after clicking 'Aggiungi'"
        );

        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Add public key drawer visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("Add public key drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("Add public key drawer close button enabled")
                .isFalse();

        softly.assertThat(drawer.title().exists(FindPolicy.VISIBLE))
                .as("Add public key drawer title visible")
                .isTrue();
        softly.assertThat(drawer.title().read())
                .as("Add public key drawer title copy")
                .isEqualTo(ADD_PUBLIC_KEY_DRAWER_TITLE);

        softly.assertThat(drawer.description().exists(FindPolicy.VISIBLE))
                .as("Add public key drawer description visible")
                .isTrue();
        String drawerSubtitle = drawer.description().read()
                .replaceFirst("^" + java.util.regex.Pattern.quote(ADD_PUBLIC_KEY_DRAWER_TITLE) + "\\s+", "")
                .replaceAll("\\s*\\R\\s*", " ")
                .replace(" .", ".")
                .trim();
        softly.assertThat(drawerSubtitle)
                .as("Add public key drawer description copy")
                .isEqualTo(ADD_PUBLIC_KEY_DRAWER_DESCRIPTION);

        var keyNameElement = drawer.nameInput().get(FindPolicy.VISIBLE);
        softly.assertThat(keyNameElement)
                .as("Key name TextField visible")
                .isPresent();
        keyNameElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Key name TextField enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.nameInput().getLabelText())
                .as("Key name TextField label")
                .isEqualTo(KEY_NAME_INPUT_LABEL);
        softly.assertThat(drawer.nameInput().read())
                .as("Key name TextField initial value")
                .isEmpty();
        softly.assertThat(drawer.nameInput().getHelperText(KEY_NAME_INFO_ID))
                .as("Key name TextField helper text")
                .isEqualTo(KEY_NAME_INFO_TEXT);

        var publicKeyElement = drawer.publicKeyInput().get(FindPolicy.VISIBLE);
        softly.assertThat(publicKeyElement)
                .as("Public key TextField visible")
                .isPresent();
        publicKeyElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Public key TextField enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.publicKeyInput().getLabelText())
                .as("Public key TextField label")
                .isEqualTo(PUBLIC_KEY_INPUT_LABEL);
        softly.assertThat(drawer.publicKeyInput().read())
                .as("Public key TextField initial value")
                .isEmpty();

        softly.assertThat(drawer.insertButton().exists(FindPolicy.VISIBLE))
                .as("Insert public key button visible")
                .isTrue();
        softly.assertThat(drawer.insertButton().isDisabled())
                .as("Insert public key button enabled")
                .isFalse();
        softly.assertThat(drawer.insertButton().read())
                .as("Insert public key button copy")
                .isEqualTo(INSERT_KEY_BUTTON_LABEL);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "ClientAddPublicKeyDrawer did not close after clicking close button"
        );
        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Add public key drawer closed")
                .isFalse();
    }

    private void assertEmptyTable(SoftAssertions softly, Table table, String tableName) {
        PollingUtils.pollUntil(
                () -> {
                    List<List<String>> rows = table.readCurrentRows();
                    return !rows.isEmpty() && !rows.get(0).isEmpty() && !rows.get(0).get(0).isBlank();
                },
                Boolean::booleanValue,
                "%s table did not finish loading".formatted(tableName)
        );

        List<List<String>> allRows = table.readCurrentRows();
        List<List<String>> dataRows = allRows.stream()
                .filter(row -> !isEmptyStateRow(row))
                .toList();
        softly.assertThat(dataRows)
                .as("%s table has 0 data rows", tableName)
                .isEmpty();

        softly.assertThat(allRows)
                .as("%s table displays empty state row", tableName)
                .hasSize(1);
        if (allRows.size() == 1) {
            List<String> cells = allRows.get(0);
            softly.assertThat(cells)
                    .as("%s table empty state row has single merged cell", tableName)
                    .hasSize(1);
            if (cells.size() == 1) {
                softly.assertThat(table.tBody().rows().get(0).cellComponents().get(0).exists(FindPolicy.VISIBLE))
                        .as("%s table empty state message visible", tableName)
                        .isTrue();
                softly.assertThat(cells.get(0).trim())
                        .as("%s table empty state message copy", tableName)
                        .isEqualTo(EMPTY_TABLE_MESSAGE);
            }
        }
    }

    private Client createPreconditionApiClient(User admin) {
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            return interopJourney
                    .switchChannel(Channel.BFF)
                    .withConsumer(TENANT, UserRole.ADMIN)
                    .createClient(clientConfig -> clientConfig
                            .name(RandomUtils.randomAlphanumericName("client"))
                            .description(CLIENT_DESCRIPTION)
                            .kind(ClientKind.API)
                            .users(UserRef.of(admin, TENANT))
                    )
                    .get(Client.class);
        }
    }

    private static boolean isEmptyStateRow(List<String> rowCells) {
        if (rowCells.size() != 1) {
            return false;
        }
        String cellText = rowCells.get(0);
        return cellText != null && EMPTY_TABLE_MESSAGE.equals(cellText.trim());
    }
}

package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.client_management.infrastructure.page.MyInteropApiClientCreatePage;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAddMembersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainMembersSection;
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
public class WebMyInteropApiClientCreatePageContractTest {

    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/gestione-client/api-interop";
    private static final String BACK_TO_CLIENTS_LABEL = "Torna ai client";

    private static final String PAGE_TITLE = "Crea nuovo client";
    private static final String PAGE_DESCRIPTION =
            "Una volta creato il client, potrai sempre aggiungere e rimuovere operatori e chiavi pubbliche da utilizzare per accedere agli e-service degli erogatori";

    private static final String GENERAL_INFO_TITLE = "Informazioni generali";
    private static final String NAME_LABEL = "Nome del client (richiesto)";
    private static final String NAME_HELPER_TEXT =
            "Ti aiuta a distinguerlo dagli altri. Min 5 caratteri, max 60 caratteri";
    private static final String DESCRIPTION_LABEL = "Descrizione del client (richiesto)";
    private static final String DESCRIPTION_HELPER_TEXT = "Min 10 caratteri, max 250 caratteri";

    private static final String MEMBERS_SECTION_TITLE = "Membri del client";
    private static final String MEMBERS_SECTION_DESCRIPTION =
            "Potrai gestire i membri del client in ogni momento, anche dopo la creazione";
    private static final List<String> EXPECTED_USERS_TABLE_HEADERS = List.of("Nome e cognome", "");
    private static final String EMPTY_USERS_ALERT_TEXT = "Nessun utente aggiunto";
    private static final String ADD_BUTTON_LABEL = "Aggiungi";

    private static final String DRAWER_TITLE = "Aggiungi membri al client";
    private static final String DRAWER_USERS_LABEL = "Utenti selezionati";
    private static final String DRAWER_ADMIN_ALERT_TEXT =
            "Se vuoi caricare chiavi pubbliche per questo client, aggiungi anche te stesso al client";

    private static final String CREATE_BUTTON_LABEL = "Crea";

    private final WebBrowserContractValidator webContractValidator;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(MyInteropApiClientCreatePage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Client Interoperabilità create page shows the expected structure, members drawer and exit dialog",
                                page -> {
                                },
                                page -> assertSoftly(softly -> {
                                    assertHeaderAndNavigation(softly, page);
                                    assertGeneralInfoInitialState(softly, page.generalInfoSection());
                                    assertMembersSectionInitialState(softly, page.membersSection());
                                    assertFooterAndClosedDrawerInitialState(softly, page);
                                    assertMembersDrawerOpenAndClose(softly, page);
                                    assertExitDialog(softly, page);
                                })
                        )
                ));
    }

    private void assertHeaderAndNavigation(SoftAssertions softly, MyInteropApiClientCreatePage page) {
        WebNavigationAssertions.isActionLinkAbsent(BACK_TO_CLIENTS_LABEL, softly);
        WebNavigationAssertions.isBreadcrumbsAbsent(softly);
        softly.assertThat(page.exitLink().exists(FindPolicy.CLICKABLE))
                .as("The exit link must be clickable")
                .isTrue();
        softly.assertThat(page.exitLink().read())
                .as("The exit link text must be correct")
                .contains("Esci");
        softly.assertThat(page.exitLink().getHref())
                .as("The exit link must be correct")
                .isEqualTo(EXPECTED_EXIT_LINK_HREF);

        softly.assertThat(page.pageTitle().exists(FindPolicy.VISIBLE))
                .as("Page title h1 visible")
                .isTrue();
        softly.assertThat(page.pageTitle().read())
                .as("Page title copy")
                .isEqualTo(PAGE_TITLE);
        softly.assertThat(page.pageDescription().exists(FindPolicy.VISIBLE))
                .as("Page description visible")
                .isTrue();
        softly.assertThat(page.pageDescription().read())
                .as("Page description copy")
                .isEqualTo(PAGE_DESCRIPTION);
    }

    private void assertGeneralInfoInitialState(
            SoftAssertions softly,
            ProducerKeychainGeneralInfoSection section
    ) {
        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("General info section card visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().read())
                .as("General info section title")
                .isEqualTo(GENERAL_INFO_TITLE);

        softly.assertThat(section.nameInput().getLabelText())
                .as("Name input label")
                .isEqualTo(NAME_LABEL);
        var nameInputElement = section.nameInput().get(FindPolicy.VISIBLE);
        softly.assertThat(nameInputElement)
                .as("Name input visible")
                .isPresent();
        nameInputElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Name input enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(section.nameInput().read())
                .as("Name input initially empty")
                .isEmpty();
        softly.assertThat(section.nameInput().getHelperText("name-infoLabel"))
                .as("Name helper text")
                .isEqualTo(NAME_HELPER_TEXT);
        softly.assertThat(section.nameInput().getErrorMessage("name-error"))
                .as("Name error text absent initially")
                .isNullOrEmpty();

        softly.assertThat(section.descriptionInput().getLabelText())
                .as("Description textarea label")
                .isEqualTo(DESCRIPTION_LABEL);
        var descriptionInputElement = section.descriptionInput().get(FindPolicy.VISIBLE);
        softly.assertThat(descriptionInputElement)
                .as("Description textarea visible")
                .isPresent();
        descriptionInputElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Description textarea enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(section.descriptionInput().read())
                .as("Description textarea initially empty")
                .isEmpty();
        softly.assertThat(section.descriptionInput().getHelperText("description-infoLabel"))
                .as("Description helper text")
                .isEqualTo(DESCRIPTION_HELPER_TEXT);
        softly.assertThat(section.descriptionInput().getErrorMessage("description-error"))
                .as("Description error text absent initially")
                .isNullOrEmpty();
    }

    private void assertMembersSectionInitialState(
            SoftAssertions softly,
            ProducerKeychainMembersSection section
    ) {
        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("Members section card visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().read())
                .as("Members section title")
                .isEqualTo(MEMBERS_SECTION_TITLE);
        softly.assertThat(section.sectionDescription().read())
                .as("Members section description")
                .isEqualTo(MEMBERS_SECTION_DESCRIPTION);

        softly.assertThat(section.usersTable().exists(FindPolicy.VISIBLE))
                .as("Users table visible")
                .isTrue();
        softly.assertThat(section.usersTable().getColumnHeaders())
                .as("Users table column headers")
                .containsExactlyElementsOf(EXPECTED_USERS_TABLE_HEADERS);

        softly.assertThat(section.emptyUsersAlert().exists(FindPolicy.VISIBLE))
                .as("Empty users alert visible initially")
                .isTrue();
        softly.assertThat(section.emptyUsersAlert().isInfo())
                .as("Empty users alert has info severity")
                .isTrue();
        softly.assertThat(section.emptyUsersAlert().message().read())
                .as("Empty users alert copy")
                .isEqualTo(EMPTY_USERS_ALERT_TEXT);

        softly.assertThat(section.addMemberButton().exists(FindPolicy.VISIBLE))
                .as("Add member button visible")
                .isTrue();
        softly.assertThat(section.addMemberButton().isDisabled())
                .as("Add member button enabled")
                .isFalse();
        softly.assertThat(section.addMemberButton().read())
                .as("Add member button copy")
                .isEqualTo(ADD_BUTTON_LABEL);
    }

    private void assertFooterAndClosedDrawerInitialState(
            SoftAssertions softly,
            MyInteropApiClientCreatePage page
    ) {
        softly.assertThat(page.createButton().exists(FindPolicy.VISIBLE))
                .as("Submit button 'Crea' visible")
                .isTrue();
        softly.assertThat(page.createButton().isDisabled())
                .as("Submit button 'Crea' enabled initially")
                .isFalse();
        softly.assertThat(page.createButton().read())
                .as("Submit button copy")
                .isEqualTo(CREATE_BUTTON_LABEL);

        softly.assertThat(page.addOperatorsDrawer().exists(FindPolicy.VISIBLE))
                .as("Add operators drawer closed initially")
                .isFalse();
    }

    private void assertMembersDrawerOpenAndClose(
            SoftAssertions softly,
            MyInteropApiClientCreatePage page
    ) {
        ClientAddMembersDrawer drawer = page.addOperatorsDrawer();

        page.membersSection().addMemberButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                visible -> visible,
                "ClientAddMembersDrawer did not open after clicking 'Aggiungi'"
        );

        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("Drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("Drawer close button enabled")
                .isFalse();
        softly.assertThat(drawer.title().read())
                .as("Drawer title")
                .isEqualTo(DRAWER_TITLE);
        softly.assertThat(drawer.selectedUsersInput().getLabelText())
                .as("Drawer autocomplete label")
                .isEqualTo(DRAWER_USERS_LABEL);

        var comboboxElement = drawer.selectedUsersInput().get(FindPolicy.VISIBLE);
        softly.assertThat(comboboxElement)
                .as("Drawer autocomplete combobox visible")
                .isPresent();
        comboboxElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("Drawer autocomplete combobox enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.selectedUsersInput().read())
                .as("Drawer autocomplete combobox initially empty")
                .isEmpty();

        softly.assertThat(drawer.adminInfoAlert().exists(FindPolicy.VISIBLE))
                .as("Drawer admin info alert visible")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().isInfo())
                .as("Drawer admin info alert has info severity")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().message().read())
                .as("Drawer admin info alert copy")
                .isEqualTo(DRAWER_ADMIN_ALERT_TEXT);

        softly.assertThat(drawer.confirmAddButton().exists(FindPolicy.VISIBLE))
                .as("Drawer confirm 'Aggiungi' button visible")
                .isTrue();
        softly.assertThat(drawer.confirmAddButton().isDisabled())
                .as("Drawer confirm 'Aggiungi' button enabled")
                .isFalse();
        softly.assertThat(drawer.confirmAddButton().read())
                .as("Drawer confirm button copy")
                .isEqualTo(ADD_BUTTON_LABEL);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                closed -> closed,
                "ClientAddMembersDrawer did not close after clicking close button"
        );
    }

    /** Must be the last step of a scenario because "Esci" navigates away. */
    private void assertExitDialog(SoftAssertions softly, MyInteropApiClientCreatePage page) {
        String name = RandomUtils.randomAlphanumericName("client-exit", 12);
        page.generalInfoSection().nameInput().cleanAndWriteAndAssert(name);
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        softly.assertThat(dialog.backToEditingButton().isDisabled())
                .as("Back to editing must be enabled")
                .isFalse();
        softly.assertThat(dialog.exitButton().isDisabled())
                .as("Exit must be enabled")
                .isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();
        softly.assertThat(currentUrl())
                .as("User must stay on the create page")
                .endsWith("/crea");
        softly.assertThat(page.generalInfoSection().nameInput().read())
                .as("Entered value must be preserved")
                .isEqualTo(name);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                () -> currentUrl(),
                url -> url.endsWith(EXPECTED_EXIT_LINK_HREF.replace("/ui/it", "")),
                "User was not redirected to the client list"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }

}

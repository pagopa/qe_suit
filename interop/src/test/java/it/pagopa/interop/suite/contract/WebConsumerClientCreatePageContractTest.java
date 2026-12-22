package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.client_management.infrastructure.page.MyEServiceApiClientCreatePage;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAddMembersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainMembersSection;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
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
public class WebConsumerClientCreatePageContractTest {

    private static final Tenant TARGET_TENANT = Tenant.COMUNE_DI_MILANO;

    private static final String BACK_TO_CLIENTS_LABEL = "Torna ai client";
    private static final String EXPECTED_EXIT_LINK_HREF = "/ui/it/gestione-client/api-e-service";
    private static final String CREATE_PAGE_PATH_SUFFIX = "/gestione-client/api-e-service/crea";
    private static final String CLIENT_LIST_PATH_SUFFIX = "/gestione-client/api-e-service";
    private static final String PAGE_TITLE = "Crea nuovo client";
    private static final String PAGE_DESCRIPTION =
            "Una volta creato il client, potrai sempre aggiungere e rimuovere operatori e chiavi pubbliche da utilizzare per accedere agli e-service degli erogatori";

    private static final String GENERAL_INFO_TITLE = "Informazioni generali";
    private static final String NAME_LABEL = "Nome del client (richiesto)";
    private static final String NAME_HELPER_TEXT =
            "Ti aiuta a distinguerlo dagli altri. Min 5 caratteri, max 60 caratteri";
    private static final String NAME_MAX_LENGTH = "60";
    private static final String DESCRIPTION_LABEL = "Descrizione del client (richiesto)";
    private static final String DESCRIPTION_HELPER_TEXT = "Min 10 caratteri, max 250 caratteri";
    private static final String DESCRIPTION_MAX_LENGTH = "250";

    private static final String MEMBERS_SECTION_TITLE = "Membri del client";
    private static final String MEMBERS_SECTION_DESCRIPTION =
            "Potrai gestire i membri del client in ogni momento, anche dopo la creazione";
    private static final List<String> EXPECTED_USERS_TABLE_HEADERS = List.of("Nome e cognome", "");
    private static final String EMPTY_USERS_ALERT_TEXT = "Nessun utente aggiunto";
    private static final String ADD_BUTTON_LABEL = "Aggiungi";
    private static final String DELETE_MEMBER_BUTTON_LABEL = "Elimina";

    private static final String DRAWER_TITLE = "Aggiungi membri al client";
    private static final String DRAWER_USERS_LABEL = "Utenti selezionati";
    private static final String DRAWER_ADMIN_ALERT_TEXT =
            "Se vuoi caricare chiavi pubbliche per questo client, aggiungi anche te stesso al client";

    private static final String CREATE_BUTTON_LABEL = "Crea";
    private static final String REQUIRED_FIELD_ERROR = "Campo richiesto";
    private static final String NAME_MIN_LENGTH_ERROR = "Questo campo deve contenere almeno 5 caratteri";
    private static final String DESCRIPTION_MIN_LENGTH_ERROR = "Questo campo deve contenere almeno 10 caratteri";

    private final WebBrowserContractValidator webContractValidator;

    @TestFactory
    @DisplayName("Consumer client create page UI contract")
    Stream<DynamicTest> consumerClientCreatePageContract() {
        User adminUser = User.getTenantAdmin(TARGET_TENANT);

        return webContractValidator
                .as(adminUser, TARGET_TENANT)
                .on(MyEServiceApiClientCreatePage.class)
                .tests(Stream.of(consumerClientCreateScenario()));
    }

    private WebScenario<MyEServiceApiClientCreatePage> consumerClientCreateScenario() {
        return new WebScenario<>(
                "Consumer client create page exposes expected copy, members drawer, client-side validations and exit confirmation dialog",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    assertNavigationAndHeader(softly, page);
                    assertGeneralInfoInitialState(softly, page.generalInfoSection());
                    assertMembersSectionInitialState(softly, page.membersSection());
                    assertFooterAndClosedDrawerInitialState(softly, page);
                    assertDrawerAndMembersTableInteraction(softly, page);
                    assertClientSideValidations(softly, page);
                    assertExitConfirmationDialog(softly, page);
                })
        );
    }

    private void assertNavigationAndHeader(SoftAssertions softly, MyEServiceApiClientCreatePage page) {
        WebNavigationAssertions.isActionLinkAbsent(BACK_TO_CLIENTS_LABEL, softly);
        WebNavigationAssertions.isBreadcrumbsAbsent(softly);

        softly.assertThat(page.exitLink().exists(FindPolicy.CLICKABLE))
                .as("HDR-03: Exit link clickable")
                .isTrue();
        softly.assertThat(page.exitLink().read())
                .as("HDR-03: Exit link copy")
                .contains("Esci");
        softly.assertThat(page.exitLink().getHref())
                .as("HDR-03: Exit link href")
                .isEqualTo(EXPECTED_EXIT_LINK_HREF);

        softly.assertThat(page.pageTitle().exists(FindPolicy.VISIBLE))
                .as("HDR-04: Page title h1 visible")
                .isTrue();
        softly.assertThat(page.pageTitle().read())
                .as("HDR-04: Page title copy")
                .isEqualTo(PAGE_TITLE);

        softly.assertThat(page.pageDescription().exists(FindPolicy.VISIBLE))
                .as("HDR-05: Page description visible")
                .isTrue();
        softly.assertThat(page.pageDescription().read())
                .as("HDR-05: Page description copy")
                .isEqualTo(PAGE_DESCRIPTION);
    }

    private void assertGeneralInfoInitialState(
            SoftAssertions softly,
            ProducerKeychainGeneralInfoSection section
    ) {
        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("INF-01: General info section card visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().read())
                .as("INF-02: General info section title")
                .isEqualTo(GENERAL_INFO_TITLE);

        softly.assertThat(section.nameInput().getLabelText())
                .as("INF-03: Name input label")
                .isEqualTo(NAME_LABEL);
        var nameInputElement = section.nameInput().get(FindPolicy.VISIBLE);
        softly.assertThat(nameInputElement)
                .as("INF-04: Name input visible")
                .isPresent();
        nameInputElement.ifPresent(element -> {
            Map<String, String> attrs = element.getAttributes();
            softly.assertThat(attrs)
                    .as("INF-04: Name input enabled")
                    .doesNotContainKey("disabled");
            softly.assertThat(attrs.get("maxlength"))
                    .as("INF-04, VAL-04: Name input maxlength")
                    .isEqualTo(NAME_MAX_LENGTH);
        });
        softly.assertThat(section.nameInput().read())
                .as("INF-04: Name input initially empty")
                .isEmpty();
        softly.assertThat(section.nameInput().getHelperText("name-infoLabel"))
                .as("INF-05: Name helper text")
                .isEqualTo(NAME_HELPER_TEXT);
        softly.assertThat(section.nameInput().getErrorMessage("name-error"))
                .as("INF-05: Name error text absent initially")
                .isNullOrEmpty();

        softly.assertThat(section.descriptionInput().getLabelText())
                .as("INF-06: Description textarea label")
                .isEqualTo(DESCRIPTION_LABEL);
        var descriptionInputElement = section.descriptionInput().get(FindPolicy.VISIBLE);
        softly.assertThat(descriptionInputElement)
                .as("INF-07: Description textarea visible")
                .isPresent();
        descriptionInputElement.ifPresent(element -> {
            Map<String, String> attrs = element.getAttributes();
            softly.assertThat(attrs)
                    .as("INF-07: Description textarea enabled")
                    .doesNotContainKey("disabled");
            softly.assertThat(attrs.get("maxlength"))
                    .as("INF-07, VAL-08: Description textarea maxlength")
                    .isEqualTo(DESCRIPTION_MAX_LENGTH);
        });
        softly.assertThat(section.descriptionInput().read())
                .as("INF-07: Description textarea initially empty")
                .isEmpty();
        softly.assertThat(section.descriptionInput().getHelperText("description-infoLabel"))
                .as("INF-08: Description helper text")
                .isEqualTo(DESCRIPTION_HELPER_TEXT);
        softly.assertThat(section.descriptionInput().getErrorMessage("description-error"))
                .as("INF-08: Description error text absent initially")
                .isNullOrEmpty();
    }

    private void assertMembersSectionInitialState(
            SoftAssertions softly,
            ProducerKeychainMembersSection section
    ) {
        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("USR-01: Members section card visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().read())
                .as("USR-02: Members section title")
                .isEqualTo(MEMBERS_SECTION_TITLE);
        softly.assertThat(section.sectionDescription().read())
                .as("USR-03: Members section description")
                .isEqualTo(MEMBERS_SECTION_DESCRIPTION);

        softly.assertThat(section.usersTable().exists(FindPolicy.VISIBLE))
                .as("USR-04: Users table visible")
                .isTrue();
        softly.assertThat(section.usersTable().getColumnHeaders())
                .as("USR-04: Users table column headers")
                .containsExactlyElementsOf(EXPECTED_USERS_TABLE_HEADERS);

        softly.assertThat(section.emptyUsersAlert().exists(FindPolicy.VISIBLE))
                .as("USR-05: Empty users alert visible initially")
                .isTrue();
        softly.assertThat(section.emptyUsersAlert().isInfo())
                .as("USR-05: Empty users alert has info severity")
                .isTrue();
        softly.assertThat(section.emptyUsersAlert().message().read())
                .as("USR-05: Empty users alert copy")
                .isEqualTo(EMPTY_USERS_ALERT_TEXT);

        softly.assertThat(section.addMemberButton().exists(FindPolicy.VISIBLE))
                .as("USR-06: Add member button visible")
                .isTrue();
        softly.assertThat(section.addMemberButton().isDisabled())
                .as("USR-06: Add member button enabled")
                .isFalse();
        softly.assertThat(section.addMemberButton().read())
                .as("USR-06: Add member button copy")
                .isEqualTo(ADD_BUTTON_LABEL);
    }

    private void assertFooterAndClosedDrawerInitialState(
            SoftAssertions softly,
            MyEServiceApiClientCreatePage page
    ) {
        softly.assertThat(page.createButton().exists(FindPolicy.VISIBLE))
                .as("FTR-01: Submit button 'Crea' visible")
                .isTrue();
        softly.assertThat(page.createButton().isDisabled())
                .as("FTR-01: Submit button 'Crea' enabled initially")
                .isFalse();
        softly.assertThat(page.createButton().read())
                .as("FTR-01: Submit button copy")
                .isEqualTo(CREATE_BUTTON_LABEL);

        softly.assertThat(page.addMembersDrawer().exists(FindPolicy.VISIBLE))
                .as("DRW-01: Add members drawer closed initially")
                .isFalse();
    }

    private void assertDrawerAndMembersTableInteraction(
            SoftAssertions softly,
            MyEServiceApiClientCreatePage page
    ) {
        ProducerKeychainMembersSection membersSection = page.membersSection();
        ClientAddMembersDrawer drawer = page.addMembersDrawer();

        membersSection.addMemberButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                visible -> visible,
                "ClientAddMembersDrawer did not open after clicking 'Aggiungi'"
        );

        softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                .as("DRW-02: Drawer close button visible")
                .isTrue();
        softly.assertThat(drawer.closeButton().isDisabled())
                .as("DRW-02: Drawer close button enabled")
                .isFalse();
        softly.assertThat(drawer.title().read())
                .as("DRW-03: Drawer title")
                .isEqualTo(DRAWER_TITLE);
        softly.assertThat(drawer.selectedUsersInput().getLabelText())
                .as("DRW-04: Drawer autocomplete label")
                .isEqualTo(DRAWER_USERS_LABEL);

        var comboboxElement = drawer.selectedUsersInput().get(FindPolicy.VISIBLE);
        softly.assertThat(comboboxElement)
                .as("DRW-05: Drawer autocomplete combobox visible")
                .isPresent();
        comboboxElement.ifPresent(element -> softly.assertThat(element.getAttributes())
                .as("DRW-05: Drawer autocomplete combobox enabled")
                .doesNotContainKey("disabled"));
        softly.assertThat(drawer.selectedUsersInput().read())
                .as("DRW-05: Drawer autocomplete combobox initially empty")
                .isEmpty();

        softly.assertThat(drawer.adminInfoAlert().exists(FindPolicy.VISIBLE))
                .as("DRW-06: Drawer admin info alert visible")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().isInfo())
                .as("DRW-06: Drawer admin info alert has info severity")
                .isTrue();
        softly.assertThat(drawer.adminInfoAlert().message().read())
                .as("DRW-06: Drawer admin info alert copy")
                .isEqualTo(DRAWER_ADMIN_ALERT_TEXT);

        softly.assertThat(drawer.confirmAddButton().exists(FindPolicy.VISIBLE))
                .as("DRW-07: Drawer confirm 'Aggiungi' button visible")
                .isTrue();
        softly.assertThat(drawer.confirmAddButton().isDisabled())
                .as("DRW-07: Drawer confirm 'Aggiungi' button enabled")
                .isFalse();
        softly.assertThat(drawer.confirmAddButton().read())
                .as("DRW-07: Drawer confirm button copy")
                .isEqualTo(ADD_BUTTON_LABEL);

        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                closed -> closed,
                "ClientAddMembersDrawer did not close after clicking close button"
        );

        membersSection.addMemberButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                visible -> visible,
                "ClientAddMembersDrawer did not reopen"
        );

        drawer.popupButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.userOptions().isEmpty(),
                hasOptions -> hasOptions,
                "Autocomplete user options did not load inside ClientAddMembersDrawer"
        );
        String selectedUserFullName = drawer.userOptions().get(0).read();
        drawer.userOptions().get(0).click();

        boolean listboxExpanded = drawer.selectedUsersInput().get(FindPolicy.PRESENT)
                .map(WebPresentationElement::getAttributes)
                .map(attrs -> "true".equals(attrs.get("aria-expanded")))
                .orElse(false);
        if (listboxExpanded && drawer.popupButton().exists(FindPolicy.PRESENT)) {
            drawer.popupButton().click();
        }

        softly.assertThat(drawer.confirmAddButton().isDisabled())
                .as("DRW-07: Drawer confirm 'Aggiungi' button enabled when user is selected")
                .isFalse();
        drawer.confirmAddButton().click();

        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE) && !membersSection.removeMemberButtons().isEmpty(),
                updated -> updated,
                "Drawer did not close or member row did not appear in table"
        );

        softly.assertThat(membersSection.emptyUsersAlert().exists(FindPolicy.PRESENT))
                .as("USR-07: Empty users alert hidden when member is added")
                .isFalse();
        softly.assertThat(membersSection.usersTable().tBody().rows())
                .as("USR-07: Users table has 1 member row")
                .hasSize(1);
        softly.assertThat(membersSection.usersTable().tBody().rows().get(0).cellComponents().get(0).read())
                .as("USR-07: Added member full name in table row")
                .isEqualTo(selectedUserFullName);
        softly.assertThat(membersSection.removeMemberButtons())
                .as("USR-07: Remove member button present on row")
                .hasSize(1);
        softly.assertThat(membersSection.removeMemberButtons().get(0).isDisabled())
                .as("USR-07: Remove member button enabled")
                .isFalse();
        softly.assertThat(membersSection.removeMemberButtons().get(0).read())
                .as("USR-07: Remove member button copy")
                .isEqualTo(DELETE_MEMBER_BUTTON_LABEL);

        membersSection.removeMemberButtons().get(0).click();
        PollingUtils.pollUntil(
                () -> membersSection.emptyUsersAlert().exists(FindPolicy.VISIBLE),
                restored -> restored,
                "Empty users alert was not restored after removing member"
        );
        softly.assertThat(membersSection.emptyUsersAlert().message().read())
                .as("USR-07: Empty users alert restored after member removal")
                .isEqualTo(EMPTY_USERS_ALERT_TEXT);
    }

    private void assertClientSideValidations(
            SoftAssertions softly,
            MyEServiceApiClientCreatePage page
    ) {
        ProducerKeychainGeneralInfoSection generalInfo = page.generalInfoSection();

        // Empty submit (VAL-01, VAL-05)
        page.createButton().click();
        PollingUtils.pollUntil(
                () -> !generalInfo.nameInput().getErrorMessage("name-error").isBlank()
                        && !generalInfo.descriptionInput().getErrorMessage("description-error").isBlank(),
                errorsVisible -> errorsVisible,
                "Required field validation errors did not appear on empty submit"
        );
        softly.assertThat(generalInfo.nameInput().getErrorMessage("name-error"))
                .as("VAL-01: Name required validation error on empty input")
                .isEqualTo(REQUIRED_FIELD_ERROR);
        softly.assertThat(generalInfo.descriptionInput().getErrorMessage("description-error"))
                .as("VAL-05: Description required validation error on empty input")
                .isEqualTo(REQUIRED_FIELD_ERROR);

        // Whitespace-only submit (VAL-02, VAL-06)
        generalInfo.nameInput().cleanAndWriteAndAssert("     ");
        generalInfo.descriptionInput().cleanAndWriteAndAssert("          ");
        page.createButton().click();
        PollingUtils.pollUntil(
                () -> REQUIRED_FIELD_ERROR.equals(generalInfo.nameInput().getErrorMessage("name-error"))
                        && REQUIRED_FIELD_ERROR.equals(generalInfo.descriptionInput().getErrorMessage("description-error")),
                trimmedErrorsVisible -> trimmedErrorsVisible,
                "Trimmed required field validation errors did not appear on whitespace-only submit"
        );
        softly.assertThat(generalInfo.nameInput().getErrorMessage("name-error"))
                .as("VAL-02: Name required validation error on whitespace-only input")
                .isEqualTo(REQUIRED_FIELD_ERROR);
        softly.assertThat(generalInfo.descriptionInput().getErrorMessage("description-error"))
                .as("VAL-06: Description required validation error on whitespace-only input")
                .isEqualTo(REQUIRED_FIELD_ERROR);

        // Too short submit (VAL-03, VAL-07)
        generalInfo.nameInput().cleanAndWriteAndAssert("abcd");
        generalInfo.descriptionInput().cleanAndWriteAndAssert("123456789");
        page.createButton().click();
        PollingUtils.pollUntil(
                () -> NAME_MIN_LENGTH_ERROR.equals(generalInfo.nameInput().getErrorMessage("name-error"))
                        && DESCRIPTION_MIN_LENGTH_ERROR.equals(generalInfo.descriptionInput().getErrorMessage("description-error")),
                minLengthErrorsVisible -> minLengthErrorsVisible,
                "Minimum length validation errors did not appear for short inputs"
        );
        softly.assertThat(generalInfo.nameInput().getErrorMessage("name-error"))
                .as("VAL-03: Name minLength validation error (< 5 chars)")
                .isEqualTo(NAME_MIN_LENGTH_ERROR);
        softly.assertThat(generalInfo.descriptionInput().getErrorMessage("description-error"))
                .as("VAL-07: Description minLength validation error (< 10 chars)")
                .isEqualTo(DESCRIPTION_MIN_LENGTH_ERROR);
    }

    /** Must be the last step of the scenario because confirming "Esci" navigates away. */
    private void assertExitConfirmationDialog(
            SoftAssertions softly,
            MyEServiceApiClientCreatePage page
    ) {
        String name = RandomUtils.randomAlphanumericName("client-exit", 12);
        page.generalInfoSection().nameInput().cleanAndWriteAndAssert(name);
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        softly.assertThat(dialog.backToEditingButton().isDisabled())
                .as("EXD-02: Back to editing button enabled")
                .isFalse();
        softly.assertThat(dialog.exitButton().isDisabled())
                .as("EXD-02: Exit confirmation button enabled")
                .isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();
        softly.assertThat(currentUrl())
                .as("EXD-03: User stays on create page after 'Torna alla compilazione'")
                .endsWith(CREATE_PAGE_PATH_SUFFIX);
        softly.assertThat(page.generalInfoSection().nameInput().read())
                .as("EXD-03: Entered name value preserved after cancelling exit")
                .isEqualTo(name);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                WebConsumerClientCreatePageContractTest::currentUrl,
                url -> url.endsWith(CLIENT_LIST_PATH_SUFFIX),
                "EXD-04: User was not redirected to the client list after confirming exit"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }
}


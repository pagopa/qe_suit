package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.producer_keychain.application.ProducerKeychainFactory;
import it.pagopa.interop.common.producer_keychain.application.ProducerKeychainUseCase;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerKeychainCreatePage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.AddUsersToKeychainDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainMembersSection;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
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
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {
            "channel.web.browser=chrome"
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerKeychainCreatePageContractTest {

    private static final Tenant TARGET_TENANT = Tenant.COMUNE_DI_MILANO;

    private static final String BACK_TO_KEYCHAINS_LABEL = "Torna ai portachiavi";
    private static final String PROVIDE_HREF = "/ui/it/erogazione";
    private static final String PROVIDE_KEYCHAINS_HREF = "/ui/it/erogazione/portachiavi";
    private static final List<String> EXPECTED_BREADCRUMBS = List.of(
            "Erogazione", "Portachiavi erogatore", "Crea portachiavi"
    );
    private static final String PAGE_TITLE = "Crea portachiavi";

    private static final String GENERAL_INFO_TITLE = "Informazioni generali";
    private static final String NAME_LABEL = "Nome del portachiavi";
    private static final String NAME_HELPER_TEXT =
            "Ti aiuta a distinguerlo dagli altri. Min 5 caratteri, max 60 caratteri";
    private static final String NAME_MAX_LENGTH = "60";
    private static final String DESCRIPTION_LABEL = "Descrizione del portachiavi";
    private static final String DESCRIPTION_HELPER_TEXT = "Min 10 caratteri, max 250 caratteri";
    private static final String DESCRIPTION_MAX_LENGTH = "250";

    private static final String MEMBERS_SECTION_TITLE = "Membri del portachiavi";
    private static final String MEMBERS_SECTION_DESCRIPTION =
            "Potrai gestire i membri del portachiavi in ogni momento, anche dopo la creazione";
    private static final List<String> EXPECTED_USERS_TABLE_HEADERS = List.of("Nome e cognome", "");
    private static final String EMPTY_USERS_ALERT_TEXT = "Nessun utente aggiunto";
    private static final String ADD_BUTTON_LABEL = "Aggiungi";
    private static final String DELETE_MEMBER_BUTTON_LABEL = "Elimina";

    private static final String DRAWER_TITLE = "Aggiungi membri al portachiavi";
    private static final String DRAWER_USERS_LABEL = "Utenti selezionati";
    private static final String DRAWER_ADMIN_ALERT_TEXT =
            "Se vuoi caricare chiavi pubbliche per questo portachiavi, aggiungi anche te stesso";

    private static final String CREATE_BUTTON_LABEL = "Crea";
    private static final String REQUIRED_FIELD_ERROR = "Campo richiesto";
    private static final String NAME_MIN_LENGTH_ERROR = "Questo campo deve contenere almeno 5 caratteri";
    private static final String DESCRIPTION_MIN_LENGTH_ERROR = "Questo campo deve contenere almeno 10 caratteri";

    private final WebBrowserContractValidator webContractValidator;

    /**
     * Verifica il contratto tecnico UI della pagina di creazione portachiavi erogatore
     * ({@code /erogazione/portachiavi/crea}) in un unico {@link WebScenario}, dopo aver
     * predisposto un portachiavi erogatore via BFF con l'utente amministratore corrente.
     */
    @TestFactory
    @DisplayName("Producer keychain create page UI contract")
    Stream<DynamicTest> producerKeychainCreatePageContract() {
        User adminUser = User.getTenantAdmin(TARGET_TENANT);

        return webContractValidator
                .as(adminUser, TARGET_TENANT)
                .on(ProducerKeychainCreatePage.class)
                .tests(Stream.of(producerKeychainCreateScenario()));
    }

    private WebScenario<ProducerKeychainCreatePage> producerKeychainCreateScenario() {
        return new WebScenario<>(
                "Producer keychain create page exposes expected initial copy, members drawer and client-side validations",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    assertHeaderAndBreadcrumbs(softly, page);
                    assertGeneralInfoInitialState(softly, page.generalInfoSection());
                    assertMembersSectionInitialState(softly, page.membersSection());
                    assertFooterAndClosedDrawerInitialState(softly, page);
                    assertDrawerAndMembersTableInteraction(softly, page);
                    assertClientSideValidations(softly, page);
                    //--Start assertions for QA-18872 - QA-19844
                    backButtonAbsenceCheck();
                    breadcrumbsAbsenceCheck();
                    Assertions.assertThat(page.exitLink().exists(FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
                    Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
                    Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo(PROVIDE_KEYCHAINS_HREF);
                    assertExitDialog(page);
                    //--End assertions for QA-18872 - QA-19844

                })
        );
    }

    /** Must be the last step of a scenario because "Esci" navigates away. */
    private void assertExitDialog(ProducerKeychainCreatePage page) {
        String name = RandomUtils.randomAlphanumericName("portachiavi-exit", 12);
        page.generalInfoSection().nameInput().cleanAndWriteAndAssert(name);
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        Assertions.assertThat(dialog.backToEditingButton().isDisabled()).as("Back to editing must be enabled").isFalse();
        Assertions.assertThat(dialog.exitButton().isDisabled()).as("Exit must be enabled").isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();
        Assertions.assertThat(currentUrl()).as("User must stay on the create page").endsWith("/crea");
        Assertions.assertThat(page.generalInfoSection().nameInput().read())
                .as("Entered value must be preserved")
                .isEqualTo(name);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                () -> currentUrl(),
                url -> url.endsWith(PROVIDE_KEYCHAINS_HREF.replace("/ui/it", "")),
                "User was not redirected to the producer keychains list"
        );
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }

    private static void backButtonAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='" + BACK_TO_KEYCHAINS_LABEL + "']"),
                        FindPolicy.PRESENT))
                .as("Back to keychains link should not be present").isFalse();
    }

    private static void breadcrumbsAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//nav[contains(@class, 'MuiBreadcrumbs-root')]"),
                        FindPolicy.PRESENT))
                .as("Breadcrumbs should not be present").isFalse();
    }

    private void assertHeaderAndBreadcrumbs(SoftAssertions softly, ProducerKeychainCreatePage page) {
        softly.assertThat(page.pageTitle().exists(FindPolicy.VISIBLE))
                .as("HDR-06: Page title h1 visible")
                .isTrue();
        softly.assertThat(page.pageTitle().read())
                .as("HDR-06: Page title copy")
                .isEqualTo(PAGE_TITLE);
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
                    .as("INF-04, VAL-03: Name input maxlength")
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
                    .as("INF-07, VAL-06: Description textarea maxlength")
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
            ProducerKeychainCreatePage page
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

        softly.assertThat(page.addUsersDrawer().exists(FindPolicy.VISIBLE))
                .as("DRW-01: Add users drawer closed initially")
                .isFalse();
    }

    private void assertDrawerAndMembersTableInteraction(
            SoftAssertions softly,
            ProducerKeychainCreatePage page
    ) {
        ProducerKeychainMembersSection membersSection = page.membersSection();
        AddUsersToKeychainDrawer drawer = page.addUsersDrawer();

        membersSection.addMemberButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                visible -> visible,
                "AddUsersToKeychainDrawer did not open after clicking 'Aggiungi'"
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
                .as("DRW-07: Drawer confirm 'Aggiungi' button enabled for ADMIN")
                .isFalse();
        softly.assertThat(drawer.confirmAddButton().read())
                .as("DRW-07: Drawer confirm button copy")
                .isEqualTo(ADD_BUTTON_LABEL);

        // Verifica chiusura drawer tramite closeButton (DRW-02)
        drawer.closeButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.exists(FindPolicy.VISIBLE),
                closed -> closed,
                "AddUsersToKeychainDrawer did not close after clicking close button"
        );

        // Riapertura drawer, selezione di un utente e verifica popolamento/rimozione in tabella (USR-07)
        membersSection.addMemberButton().click();
        PollingUtils.pollUntil(
                () -> drawer.exists(FindPolicy.VISIBLE),
                visible -> visible,
                "AddUsersToKeychainDrawer did not reopen"
        );

        drawer.popupButton().click();
        PollingUtils.pollUntil(
                () -> !drawer.userOptions().isEmpty(),
                hasOptions -> hasOptions,
                "Autocomplete user options did not load inside AddUsersToKeychainDrawer"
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
        softly.assertThat(membersSection.usersTable().tBody().rows().get(0).cells().get(0).read())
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
            ProducerKeychainCreatePage page
    ) {
        ProducerKeychainGeneralInfoSection generalInfo = page.generalInfoSection();

        page.createButton().click();
        PollingUtils.pollUntil(
                () -> !generalInfo.nameInput().getErrorMessage("name-error").isBlank()
                        && !generalInfo.descriptionInput().getErrorMessage("description-error").isBlank(),
                errorsVisible -> errorsVisible,
                "Required field validation errors did not appear on empty submit"
        );
        softly.assertThat(generalInfo.nameInput().getErrorMessage("name-error"))
                .as("VAL-01: Name required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);
        softly.assertThat(generalInfo.descriptionInput().getErrorMessage("description-error"))
                .as("VAL-04: Description required validation error")
                .isEqualTo(REQUIRED_FIELD_ERROR);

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
                .as("VAL-02: Name minLength validation error (< 5 chars)")
                .isEqualTo(NAME_MIN_LENGTH_ERROR);
        softly.assertThat(generalInfo.descriptionInput().getErrorMessage("description-error"))
                .as("VAL-05: Description minLength validation error (< 10 chars)")
                .isEqualTo(DESCRIPTION_MIN_LENGTH_ERROR);
    }
}


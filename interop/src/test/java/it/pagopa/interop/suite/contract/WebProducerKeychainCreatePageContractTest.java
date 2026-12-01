package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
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
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.producer_keychain.application.ProducerKeychainFactory;
import it.pagopa.interop.common.producer_keychain.application.ProducerKeychainUseCase;
import it.pagopa.interop.common.producer_keychain.application.command.ProducerKeychainCreationCommand;
import it.pagopa.interop.common.producer_keychain.domain.ProducerKeychain;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerKeychainCreatePage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.AddUsersToKeychainDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainMembersSection;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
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
    private final InteropJourney interopJourney;
    private final ProducerKeychainFactory producerKeychainFactory;
    private final ProducerKeychainUseCase producerKeychainUseCase;

    /**
     * Verifica il contratto tecnico UI della pagina di creazione portachiavi erogatore
     * ({@code /erogazione/portachiavi/crea}) in un unico {@link WebScenario}, dopo aver
     * predisposto un portachiavi erogatore via BFF con l'utente amministratore corrente.
     */
    @TestFactory
    @DisplayName("Producer keychain create page UI contract")
    Stream<DynamicTest> producerKeychainCreatePageContract() {
        User adminUser = User.getTenantAdmin(TARGET_TENANT);
        ProducerKeychain createdKeychain = createPreconditionKeychain(adminUser);

        return webContractValidator
                .as(adminUser, TARGET_TENANT)
                .on(ProducerKeychainCreatePage.class)
                .tests(Stream.of(producerKeychainCreateScenario()))
                .map(test -> dynamicTest(
                        test.getDisplayName(),
                        () -> executeWithCleanup(test, adminUser, createdKeychain)
                ));
    }

    private ProducerKeychain createPreconditionKeychain(User adminUser) {
        interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(TARGET_TENANT, adminUser);

        ProducerKeychainCreationCommand command = producerKeychainFactory.creationCommand(
                List.of(adminUser.getUserId())
        );

        return interopJourney
                .createProducerKeychain(command)
                .get(ProducerKeychain.class);
    }

    private void executeWithCleanup(
            DynamicTest test,
            User adminUser,
            ProducerKeychain createdKeychain
    ) throws Throwable {
        Throwable primaryFailure = null;
        try {
            test.getExecutable().execute();
        } catch (Throwable failure) {
            primaryFailure = failure;
            throw failure;
        } finally {
            try {
                interopJourney
                        .switchChannel(Channel.BFF)
                        .withProducer(TARGET_TENANT, adminUser);
                producerKeychainUseCase.deleteProducerKeychain(createdKeychain.getRef());
            } catch (Throwable cleanupFailure) {
                if (primaryFailure != null) {
                    primaryFailure.addSuppressed(cleanupFailure);
                } else {
                    throw cleanupFailure;
                }
            }
        }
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
                })
        );
    }

    private void assertHeaderAndBreadcrumbs(SoftAssertions softly, ProducerKeychainCreatePage page) {
        var backLinkElement = page.backToKeychainsLink().get(FindPolicy.VISIBLE);
        softly.assertThat(backLinkElement)
                .as("HDR-01: Back link 'Torna ai portachiavi' visible")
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
        softly.assertThat(page.backToKeychainsLink().getHref())
                .as("HDR-01: Back link href")
                .endsWith(PROVIDE_KEYCHAINS_HREF);

        softly.assertThat(page.breadcrumbs().exists(FindPolicy.VISIBLE))
                .as("HDR-02: Breadcrumbs visible")
                .isTrue();
        softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("HDR-02: Breadcrumb items in exact order")
                .containsExactlyElementsOf(EXPECTED_BREADCRUMBS);
        softly.assertThat(page.breadcrumbs().links())
                .as("HDR-03..HDR-05: First two breadcrumb items are links, current item is plain text")
                .hasSize(2);
        softly.assertThat(page.breadcrumbs().links().stream().map(Link::getHref).toList())
                .as("HDR-03, HDR-04: Breadcrumb link hrefs")
                .containsExactly(PROVIDE_HREF, PROVIDE_KEYCHAINS_HREF);
        softly.assertThat(page.breadcrumbs().getLastItemText())
                .as("HDR-05: Current breadcrumb item")
                .isEqualTo(PAGE_TITLE);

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


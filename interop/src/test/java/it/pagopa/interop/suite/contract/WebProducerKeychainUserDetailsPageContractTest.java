package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Link;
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
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerKeychainUserDetailsPage;
import it.pagopa.interop.web.eservice.infrastructure.page.component.KeychainUserActionDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainUserDetailsGeneralInfoSection;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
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
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class},
        properties = {"channel.web.browser=chrome"}
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebProducerKeychainUserDetailsPageContractTest {

    private static final Tenant TENANT = Tenant.COMUNE_DI_MILANO;

    private static final String BACK_TO_MEMBERS_LABEL = "Torna alla lista membri";
    private static final String PROVIDE_HREF = "/ui/it/erogazione";
    private static final String PROVIDE_KEYCHAINS_HREF = "/ui/it/erogazione/portachiavi";
    private static final List<String> EXPECTED_BREADCRUMBS = List.of(
            "Erogazione",
            "Portachiavi erogatore",
            "Gestisci portachiavi",
            "Gestisci utente"           // the as-is in dev environment as it was asked; in collaudo it is "Gestisci utente del portachiavi", thus it may cause some problems during tests
    );

    private static final String REMOVE_FROM_KEYCHAIN_LABEL = "Rimuovi dal portachiavi";
    private static final String DELETE_LABEL = "Elimina";

    private static final String GENERAL_INFO_TITLE = "Informazioni generali";
    private static final String PRODUCT_ROLE_LABEL = "Permessi su PDND Interoperabilità";
    private static final String USER_KEYS_LINK_LABEL = "Vai alla lista delle chiavi associate all\u2019utente";

    private static final String REMOVE_DIALOG_TITLE = "Conferma rimozione utente";
    private static final String REMOVE_DIALOG_DESCRIPTION_PART =
            "L\u2019utente corrente sarà rimosso dal portachiavi corrente e non vi avrà più accesso.";
    private static final String REMOVE_DIALOG_GUIDE_LINK = "leggi la guida";

    private static final String DELETE_DIALOG_TITLE = "Inoltro ad Area Riservata per rimozione utente";
    private static final String DELETE_DIALOG_DESCRIPTION =
            "Le operazioni sulle utenze su tutti i prodotti gestiti da PagoPA avvengono attraverso il portale Area Riservata. "
                    + "Cliccando \"conferma\", verrai reindirizzato alla pagina di Area Riservata per gestire l'utente selezionato.";

    private static final String DIALOG_CANCEL_LABEL = "Annulla";
    private static final String DIALOG_CONFIRM_LABEL = "Conferma";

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
     * Verifica il contratto tecnico UI della pagina di dettaglio utente portachiavi
     * ({@code /erogazione/portachiavi/:keychainId/user/:userId}) in un unico {@link WebScenario},
     * predisponendo via BFF un portachiavi erogatore con l'utente amministratore corrente.
     */
    @TestFactory
    @DisplayName("Producer keychain user details page UI contract")
    Stream<DynamicTest> producerKeychainUserDetailsPageContract() {
        User user = User.getTenantAdmin(TENANT);
        String userId = user.getUserId().toString();
        ProducerKeychain createdKeychain = createPreconditionKeychain(user);
        String keychainId = createdKeychain.getId().toString();

        return webContractValidator
                .as(user, TENANT)
                .on(ProducerKeychainUserDetailsPage.class, keychainId, userId)
                .tests(Stream.of(producerKeychainUserDetailsScenario(keychainId)));
    }

    private ProducerKeychain createPreconditionKeychain(User user) {
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            interopJourney.switchChannel(Channel.BFF);
            ProducerKeychainCreationCommand command = producerKeychainFactory.creationCommand(
                    List.of(user.getUserId())
            );
            ProducerKeychain createdKeychain = interopJourney
                    .withProducer(TENANT, UserRole.ADMIN)
                    .createProducerKeychain(command)
                    .get(ProducerKeychain.class);
            createdKeychains.add(createdKeychain.getRef());
            return createdKeychain;
        }
    }

    private WebScenario<ProducerKeychainUserDetailsPage> producerKeychainUserDetailsScenario(String keychainId) {
        return new WebScenario<>(
                "Producer keychain user details page shows header, actions, general info and confirmation dialogs",
                page -> {
                },
                page -> assertSoftly(softly -> {
                    assertHeaderAndBreadcrumbs(softly, page, keychainId);
                    assertTopSideActions(softly, page);
                    assertGeneralInfoSection(softly, page);
                    assertActionDialogs(softly, page);
                })
        );
    }

    private void assertHeaderAndBreadcrumbs(
            SoftAssertions softly,
            ProducerKeychainUserDetailsPage page,
            String keychainId
    ) {
        softly.assertThat(page.backToMembersLink().exists(FindPolicy.VISIBLE))
                .as("HDR-01: Back to members link should be visible")
                .isTrue();
        boolean backLinkEnabled = page.backToMembersLink().get(FindPolicy.PRESENT)
                .map(el -> !el.getClasses().contains("Mui-disabled")
                        && !el.getAttributes().containsKey("disabled"))
                .orElse(false);
        softly.assertThat(backLinkEnabled)
                .as("HDR-01: Back to members link should be enabled")
                .isTrue();
        softly.assertThat(page.backToMembersLink().read())
                .as("HDR-01: Back to members link label")
                .isEqualTo(BACK_TO_MEMBERS_LABEL);
        softly.assertThat(page.backToMembersLink().getHref())
                .as("HDR-01: Back to members link href")
                .endsWith("/erogazione/portachiavi/" + keychainId + "?tab=members");

        softly.assertThat(page.breadcrumbs().exists(FindPolicy.VISIBLE))
                .as("HDR-02: Breadcrumbs should be visible")
                .isTrue();
        List<String> breadcrumbItems = page.breadcrumbs().items().stream()
                .map(Readable::read)
                .toList();
        softly.assertThat(breadcrumbItems)
                .as("HDR-02: Breadcrumbs items order")
                .containsExactlyElementsOf(EXPECTED_BREADCRUMBS);

        List<Link> breadcrumbLinks = page.breadcrumbs().links();
        softly.assertThat(breadcrumbLinks)
                .as("HDR-06: Breadcrumbs links count")
                .hasSize(3);
        if (breadcrumbLinks.size() >= 3) {
            softly.assertThat(breadcrumbLinks.get(0).getHref())
                    .as("HDR-03: Breadcrumb 1 href")
                    .endsWith(PROVIDE_HREF);
            softly.assertThat(breadcrumbLinks.get(1).getHref())
                    .as("HDR-04: Breadcrumb 2 href")
                    .endsWith(PROVIDE_KEYCHAINS_HREF);
            softly.assertThat(breadcrumbLinks.get(2).getHref())
                    .as("HDR-05: Breadcrumb 3 href")
                    .endsWith(PROVIDE_KEYCHAINS_HREF + "/" + keychainId);
        }
        softly.assertThat(page.breadcrumbs().getLastItemText())
                .as("HDR-06: Current breadcrumb text")
                .isEqualTo(EXPECTED_BREADCRUMBS.get(3));

        softly.assertThat(page.pageTitle().exists(FindPolicy.VISIBLE))
                .as("HDR-07: Page title should be visible")
                .isTrue();
        softly.assertThat(page.pageTitle().read())
                .as("HDR-07: Page title (operator full name) should not be blank")
                .isNotBlank();
    }

    private void assertTopSideActions(SoftAssertions softly, ProducerKeychainUserDetailsPage page) {
        softly.assertThat(page.removeFromKeychainButton().exists(FindPolicy.VISIBLE))
                .as("ACT-01: Remove from keychain button should be visible")
                .isTrue();
        softly.assertThat(page.removeFromKeychainButton().isDisabled())
                .as("ACT-01: Remove from keychain button should be enabled")
                .isFalse();
        softly.assertThat(page.removeFromKeychainButton().read())
                .as("ACT-01: Remove from keychain button label")
                .isEqualTo(REMOVE_FROM_KEYCHAIN_LABEL);

        softly.assertThat(page.deleteButton().exists(FindPolicy.VISIBLE))
                .as("ACT-02: Delete button should be visible")
                .isTrue();
        softly.assertThat(page.deleteButton().isDisabled())
                .as("ACT-02: Delete button should be enabled")
                .isFalse();
        softly.assertThat(page.deleteButton().read())
                .as("ACT-02: Delete button label")
                .isEqualTo(DELETE_LABEL);
    }

    private void assertGeneralInfoSection(SoftAssertions softly, ProducerKeychainUserDetailsPage page) {
        ProducerKeychainUserDetailsGeneralInfoSection section = page.generalInfoSection();

        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("INF-01: General info section should be visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().exists(FindPolicy.VISIBLE))
                .as("INF-02: General info section title should be visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().read())
                .as("INF-02: General info section title")
                .isEqualTo(GENERAL_INFO_TITLE);

        softly.assertThat(section.productRoleLabel().exists(FindPolicy.VISIBLE))
                .as("INF-03: Product role label should be visible")
                .isTrue();
        softly.assertThat(section.productRoleLabel().read())
                .as("INF-03: Product role label")
                .isEqualTo(PRODUCT_ROLE_LABEL);

        softly.assertThat(section.productRoleValue().exists(FindPolicy.VISIBLE))
                .as("INF-04: Product role value should be visible")
                .isTrue();
        softly.assertThat(section.productRoleValue().read())
                .as("INF-04: Product role value should not be blank")
                .isNotBlank();

        softly.assertThat(section.userKeysLinkButton().exists(FindPolicy.VISIBLE))
                .as("INF-05: User keys link button should be visible")
                .isTrue();
        softly.assertThat(section.userKeysLinkButton().isDisabled())
                .as("INF-05: User keys link button should be enabled")
                .isFalse();
        softly.assertThat(section.userKeysLinkButton().read())
                .as("INF-05: User keys link button label")
                .isEqualTo(USER_KEYS_LINK_LABEL);
    }

    private void assertActionDialogs(SoftAssertions softly, ProducerKeychainUserDetailsPage page) {
        KeychainUserActionDialog dialog = page.actionDialog();

        // DLG-01..DLG-03: Modale "Rimuovi dal portachiavi"
        page.removeFromKeychainButton().click();
        PollingUtils.pollUntil(
                () -> dialog.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                Duration.ofSeconds(10),
                Duration.ofMillis(250),
                "Remove user from keychain dialog did not open"
        );
        try {
            softly.assertThat(dialog.title().read())
                    .as("DLG-01: Remove dialog title")
                    .isEqualTo(REMOVE_DIALOG_TITLE);
            softly.assertThat(dialog.description().read())
                    .as("DLG-02: Remove dialog description")
                    .contains(REMOVE_DIALOG_DESCRIPTION_PART)
                    .contains(REMOVE_DIALOG_GUIDE_LINK);
            softly.assertThat(dialog.cancelButton().exists(FindPolicy.VISIBLE))
                    .as("DLG-03: Remove dialog cancel button visible")
                    .isTrue();
            softly.assertThat(dialog.cancelButton().isDisabled())
                    .as("DLG-03: Remove dialog cancel button enabled")
                    .isFalse();
            softly.assertThat(dialog.cancelButton().read())
                    .as("DLG-03: Remove dialog cancel button label")
                    .isEqualTo(DIALOG_CANCEL_LABEL);
            softly.assertThat(dialog.confirmButton().exists(FindPolicy.VISIBLE))
                    .as("DLG-03: Remove dialog confirm button visible")
                    .isTrue();
            softly.assertThat(dialog.confirmButton().isDisabled())
                    .as("DLG-03: Remove dialog confirm button enabled")
                    .isFalse();
            softly.assertThat(dialog.confirmButton().read())
                    .as("DLG-03: Remove dialog confirm button label")
                    .isEqualTo(DIALOG_CONFIRM_LABEL);
        } finally {
            dialog.cancelButton().click();
            PollingUtils.pollUntil(
                    () -> !dialog.exists(FindPolicy.VISIBLE),
                    Boolean::booleanValue,
                    Duration.ofSeconds(10),
                    Duration.ofMillis(250),
                    "Remove user from keychain dialog did not close after clicking Annulla"
            );
        }

        // DLG-04..DLG-06: Modale "Elimina"
        page.deleteButton().click();
        PollingUtils.pollUntil(
                () -> dialog.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                Duration.ofSeconds(10),
                Duration.ofMillis(250),
                "Delete operator dialog did not open"
        );
        try {
            softly.assertThat(dialog.title().read())
                    .as("DLG-04: Delete dialog title")
                    .isEqualTo(DELETE_DIALOG_TITLE);
            softly.assertThat(dialog.description().read())
                    .as("DLG-05: Delete dialog description")
                    .isEqualTo(DELETE_DIALOG_DESCRIPTION);
            softly.assertThat(dialog.cancelButton().exists(FindPolicy.VISIBLE))
                    .as("DLG-06: Delete dialog cancel button visible")
                    .isTrue();
            softly.assertThat(dialog.cancelButton().isDisabled())
                    .as("DLG-06: Delete dialog cancel button enabled")
                    .isFalse();
            softly.assertThat(dialog.cancelButton().read())
                    .as("DLG-06: Delete dialog cancel button label")
                    .isEqualTo(DIALOG_CANCEL_LABEL);
            softly.assertThat(dialog.confirmButton().exists(FindPolicy.VISIBLE))
                    .as("DLG-06: Delete dialog confirm button visible")
                    .isTrue();
            softly.assertThat(dialog.confirmButton().isDisabled())
                    .as("DLG-06: Delete dialog confirm button enabled")
                    .isFalse();
            softly.assertThat(dialog.confirmButton().read())
                    .as("DLG-06: Delete dialog confirm button label")
                    .isEqualTo(DIALOG_CONFIRM_LABEL);
        } finally {
            dialog.cancelButton().click();
            PollingUtils.pollUntil(
                    () -> !dialog.exists(FindPolicy.VISIBLE),
                    Boolean::booleanValue,
                    Duration.ofSeconds(10),
                    Duration.ofMillis(250),
                    "Delete operator dialog did not close after clicking Annulla"
            );
        }
    }
}


package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.base.Link;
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
import it.pagopa.interop.web.client_management.infrastructure.page.MyInteropApiClientUserDetailPage;
import it.pagopa.interop.web.client_management.infrastructure.page.component.OperatorActionDialog;
import it.pagopa.interop.web.client_management.infrastructure.page.component.OperatorGeneralInfoSection;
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

import java.time.Duration;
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
public class WebMyInteropApiClientUserDetailPageContractTest {

    private static final Tenant TENANT = Tenant.COMUNE_DI_MILANO;
    private static final String CLIENT_MANAGEMENT_HREF = "/ui/it/gestione-client";
    private static final String INTEROP_CLIENTS_HREF = CLIENT_MANAGEMENT_HREF + "/api-interop";
    private static final String EXPECTED_BREADCRUMBS_PATH =
            "Gestione dei client/Client Interoperabilità/Gestisci client Interoperabilità/Gestisci utente";
    private static final String EXPECTED_OPERATOR_FULL_NAME = "Sisti Mattia";

    private static final String REMOVE_FROM_CLIENT_LABEL = "Rimuovi dal client";
    private static final String DELETE_LABEL = "Elimina";

    private static final String GENERAL_INFO_TITLE = "Informazioni generali";
    private static final String PRODUCT_ROLE_LABEL = "Permessi su PDND Interoperabilità";
    private static final String EXPECTED_PRODUCT_ROLE = "Amministratore";
    private static final String OPERATOR_KEYS_LINK_LABEL =
            "Vai alla vista delle chiavi associate all\u2019utente";

    private static final String REMOVE_DIALOG_TITLE = "Conferma rimozione utente";
    private static final String REMOVE_DIALOG_DESCRIPTION =
            "Cliccando \u201Cconferma\u201D, l\u2019utente corrente sarà rimosso dal client corrente e non vi avrà più accesso. "
                    + "Per continuità, tutte le chiavi caricate da quest\u2019utente rimarranno disponibili nel client. "
                    + "Per questioni di sicurezza, si raccomanda di sostituirle e di eliminare quelle vecchie. "
                    + "Hai dubbi? Leggi la guida.";
    private static final String REMOVE_DIALOG_GUIDE_LINK_LABEL = "Leggi la guida";
    private static final String REMOVE_DIALOG_GUIDE_HREF_SUFFIX =
            "/riferimenti-tecnici/client-e-materiale-crittografico/operazioni";

    private static final String DELETE_DIALOG_TITLE = "Inoltro ad Area Riservata per rimozione utente";
    private static final String DELETE_DIALOG_DESCRIPTION =
            "Le operazioni sulle utenze su tutti i prodotti gestiti da PagoPA avvengono attraverso il portale Area Riservata. "
                    + "Cliccando \"conferma\", verrai reindirizzato alla pagina di Area Riservata per gestire l'utente selezionato.";

    private static final String DIALOG_CANCEL_LABEL = "Annulla";
    private static final String DIALOG_CONFIRM_LABEL = "Conferma";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final CurrentChannel<Channel> currentChannel;
    private final AuthSession authSession;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        User admin = User.getTenantAdmin(TENANT);
        Client client = createPreconditionApiClient(admin);
        String clientId = client.getId().toString();

        return webContractValidator
                .as(admin, TENANT)
                .on(MyInteropApiClientUserDetailPage.class, clientId, admin.getId().toString())
                .tests(contractScenario(clientId));
    }

    private Stream<WebScenario<MyInteropApiClientUserDetailPage>> contractScenario(String clientId) {
        return Stream.of(
                new WebScenario<>(
                        "My Interop API client user detail page shows expected header, actions, general info and confirmation dialogs",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                            assertHeaderAndBreadcrumbs(softly, page, clientId);
                            assertTopSideActions(softly, page);
                            assertGeneralInfoSection(softly, page);
                            assertActionDialogs(softly, page);
                        })
                )
        );
    }

    private void assertHeaderAndBreadcrumbs(
            SoftAssertions softly,
            MyInteropApiClientUserDetailPage page,
            String clientId
    ) {
        WebNavigationAssertions.isActionLinkAbsent("Torna alla lista dei client", softly);
        WebNavigationAssertions.isActionLinkAbsent("Torna alla lista membri", softly);

        page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
        softly.assertThat(page.breadcrumbs().exists(FindPolicy.VISIBLE))
                .as("Breadcrumbs container should be visible")
                .isTrue();
        List<String> expectedBreadcrumbs = List.of(EXPECTED_BREADCRUMBS_PATH.split("/"));
        softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("Breadcrumbs should be present and in the correct order")
                .containsExactlyElementsOf(expectedBreadcrumbs);

        List<Link> breadcrumbLinks = page.breadcrumbs().links();
        softly.assertThat(breadcrumbLinks)
                .as("Breadcrumbs should contain three navigation links")
                .hasSize(3);
        if (breadcrumbLinks.size() >= 3) {
            softly.assertThat(breadcrumbLinks.get(0).getHref())
                    .as("Client management breadcrumb link href")
                    .endsWith(CLIENT_MANAGEMENT_HREF);
            softly.assertThat(breadcrumbLinks.get(1).getHref())
                    .as("Interop API client list breadcrumb link href")
                    .endsWith(INTEROP_CLIENTS_HREF);
            softly.assertThat(breadcrumbLinks.get(2).getHref())
                    .as("Interop API client manage breadcrumb link href")
                    .endsWith(INTEROP_CLIENTS_HREF + "/" + clientId);
        }
        softly.assertThat(page.breadcrumbs().getLastItemText())
                .as("Current breadcrumb item text")
                .isEqualTo(expectedBreadcrumbs.get(3));

        softly.assertThat(page.title().exists(FindPolicy.VISIBLE))
                .as("Page title should be visible")
                .isTrue();
        softly.assertThat(page.title().read())
                .as("The page title must be correct")
                .isEqualTo(EXPECTED_OPERATOR_FULL_NAME);
    }

    private void assertTopSideActions(SoftAssertions softly, MyInteropApiClientUserDetailPage page) {
        softly.assertThat(page.removeFromClientButton().exists(FindPolicy.VISIBLE))
                .as("Remove from client button should be visible")
                .isTrue();
        softly.assertThat(page.removeFromClientButton().isDisabled())
                .as("Remove from client button should be enabled")
                .isFalse();
        softly.assertThat(page.removeFromClientButton().read())
                .as("Remove from client button label")
                .isEqualTo(REMOVE_FROM_CLIENT_LABEL);

        softly.assertThat(page.deleteButton().exists(FindPolicy.VISIBLE))
                .as("Delete operator button should be visible")
                .isTrue();
        softly.assertThat(page.deleteButton().isDisabled())
                .as("Delete operator button should be enabled")
                .isFalse();
        softly.assertThat(page.deleteButton().read())
                .as("Delete operator button label")
                .isEqualTo(DELETE_LABEL);
    }

    private void assertGeneralInfoSection(SoftAssertions softly, MyInteropApiClientUserDetailPage page) {
        OperatorGeneralInfoSection section = page.generalInfoSection();

        softly.assertThat(section.exists(FindPolicy.VISIBLE))
                .as("General info section should be visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().exists(FindPolicy.VISIBLE))
                .as("General info section title should be visible")
                .isTrue();
        softly.assertThat(section.sectionTitle().read())
                .as("General info section title copy")
                .isEqualTo(GENERAL_INFO_TITLE);

        softly.assertThat(section.productRoleLabel().exists(FindPolicy.VISIBLE))
                .as("Product role label should be visible")
                .isTrue();
        softly.assertThat(section.productRoleLabel().read())
                .as("Product role label copy")
                .isEqualTo(PRODUCT_ROLE_LABEL);

        softly.assertThat(section.productRoleValue().exists(FindPolicy.VISIBLE))
                .as("Product role value should be visible")
                .isTrue();
        softly.assertThat(section.productRoleValue().read())
                .as("Product role value copy")
                .isEqualTo(EXPECTED_PRODUCT_ROLE);

        softly.assertThat(section.operatorKeysLinkButton().exists(FindPolicy.VISIBLE))
                .as("Operator keys link button should be visible")
                .isTrue();
        softly.assertThat(section.operatorKeysLinkButton().isDisabled())
                .as("Operator keys link button should be enabled")
                .isFalse();
        softly.assertThat(section.operatorKeysLinkButton().read())
                .as("Operator keys link button label")
                .isEqualTo(OPERATOR_KEYS_LINK_LABEL);
    }

    private void assertActionDialogs(SoftAssertions softly, MyInteropApiClientUserDetailPage page) {
        OperatorActionDialog dialog = page.actionDialog();

        softly.assertThat(dialog.exists(FindPolicy.PRESENT))
                .as("Confirmation dialog should be absent initially")
                .isFalse();

        assertRemoveFromClientDialog(softly, page, dialog);
        assertDeleteOperatorDialog(softly, page, dialog);

        softly.assertThat(page.title().exists(FindPolicy.VISIBLE))
                .as("Page title should remain visible after dismissing dialogs")
                .isTrue();
        softly.assertThat(page.title().read())
                .as("Page title should remain unchanged after dismissing dialogs")
                .isEqualTo(EXPECTED_OPERATOR_FULL_NAME);
    }

    private void assertRemoveFromClientDialog(
            SoftAssertions softly,
            MyInteropApiClientUserDetailPage page,
            OperatorActionDialog dialog
    ) {
        page.removeFromClientButton().click();
        PollingUtils.pollUntil(
                () -> dialog.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                Duration.ofSeconds(10),
                Duration.ofMillis(250),
                "Remove operator from client dialog did not open"
        );
        try {
            softly.assertThat(dialog.exists(FindPolicy.VISIBLE))
                    .as("Remove dialog should be visible")
                    .isTrue();
            softly.assertThat(dialog.title().exists(FindPolicy.VISIBLE))
                    .as("Remove dialog title should be visible")
                    .isTrue();
            softly.assertThat(dialog.title().read())
                    .as("Remove dialog title copy")
                    .isEqualTo(REMOVE_DIALOG_TITLE);

            softly.assertThat(dialog.description().exists(FindPolicy.VISIBLE))
                    .as("Remove dialog description should be visible")
                    .isTrue();
            softly.assertThat(dialog.description().read())
                    .as("Remove dialog description copy")
                    .isEqualTo(REMOVE_DIALOG_DESCRIPTION);

            softly.assertThat(dialog.guideLink().exists(FindPolicy.VISIBLE))
                    .as("Remove dialog guide link should be visible")
                    .isTrue();
            softly.assertThat(dialog.guideLink().exists(FindPolicy.CLICKABLE))
                    .as("Remove dialog guide link should be clickable")
                    .isTrue();
            softly.assertThat(dialog.guideLink().read())
                    .as("Remove dialog guide link label")
                    .isEqualTo(REMOVE_DIALOG_GUIDE_LINK_LABEL);
            softly.assertThat(dialog.guideLink().getHref())
                    .as("Remove dialog guide link href")
                    .endsWith(REMOVE_DIALOG_GUIDE_HREF_SUFFIX);
            String guideLinkTarget = dialog.guideLink().get(FindPolicy.VISIBLE)
                    .map(el -> el.getAttributes().get("target"))
                    .orElse(null);
            softly.assertThat(guideLinkTarget)
                    .as("Remove dialog guide link target")
                    .isEqualTo("_blank");

            assertDialogActionButtons(softly, dialog, "Remove");
        } finally {
            dialog.cancelButton().click();
            PollingUtils.pollUntil(
                    () -> !dialog.exists(FindPolicy.VISIBLE),
                    Boolean::booleanValue,
                    Duration.ofSeconds(10),
                    Duration.ofMillis(250),
                    "Remove operator from client dialog did not close after clicking Annulla"
            );
        }
    }

    private void assertDeleteOperatorDialog(
            SoftAssertions softly,
            MyInteropApiClientUserDetailPage page,
            OperatorActionDialog dialog
    ) {
        page.deleteButton().click();
        PollingUtils.pollUntil(
                () -> dialog.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                Duration.ofSeconds(10),
                Duration.ofMillis(250),
                "Delete operator dialog did not open"
        );
        try {
            softly.assertThat(dialog.exists(FindPolicy.VISIBLE))
                    .as("Delete dialog should be visible")
                    .isTrue();
            softly.assertThat(dialog.title().exists(FindPolicy.VISIBLE))
                    .as("Delete dialog title should be visible")
                    .isTrue();
            softly.assertThat(dialog.title().read())
                    .as("Delete dialog title copy")
                    .isEqualTo(DELETE_DIALOG_TITLE);

            softly.assertThat(dialog.description().exists(FindPolicy.VISIBLE))
                    .as("Delete dialog description should be visible")
                    .isTrue();
            softly.assertThat(dialog.description().read())
                    .as("Delete dialog description copy")
                    .isEqualTo(DELETE_DIALOG_DESCRIPTION);

            softly.assertThat(dialog.guideLink().exists(FindPolicy.PRESENT))
                    .as("Delete dialog should not contain a guide link")
                    .isFalse();

            assertDialogActionButtons(softly, dialog, "Delete");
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

    private void assertDialogActionButtons(
            SoftAssertions softly,
            OperatorActionDialog dialog,
            String dialogName
    ) {
        softly.assertThat(dialog.cancelButton().exists(FindPolicy.VISIBLE))
                .as("%s dialog cancel button should be visible", dialogName)
                .isTrue();
        softly.assertThat(dialog.cancelButton().isDisabled())
                .as("%s dialog cancel button should be enabled", dialogName)
                .isFalse();
        softly.assertThat(dialog.cancelButton().read())
                .as("%s dialog cancel button label", dialogName)
                .isEqualTo(DIALOG_CANCEL_LABEL);

        softly.assertThat(dialog.confirmButton().exists(FindPolicy.VISIBLE))
                .as("%s dialog confirm button should be visible", dialogName)
                .isTrue();
        softly.assertThat(dialog.confirmButton().isDisabled())
                .as("%s dialog confirm button should be enabled", dialogName)
                .isFalse();
        softly.assertThat(dialog.confirmButton().read())
                .as("%s dialog confirm button label", dialogName)
                .isEqualTo(DIALOG_CONFIRM_LABEL);
    }

    private Client createPreconditionApiClient(User admin) {
        Channel previous = currentChannel.getCurrentChannel();
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            return interopJourney
                    .switchChannel(Channel.BFF)
                    .withConsumer(TENANT, UserRole.ADMIN)
                    .createClient(clientConfig -> clientConfig
                            .name(RandomUtils.randomAlphanumericName("client"))
                            .description("Descrizione del client di test")
                            .kind(ClientKind.API)
                            .users(UserRef.of(admin, TENANT))
                    )
                    .get(Client.class);
        } finally {
            interopJourney.switchChannel(previous);
        }
    }

}

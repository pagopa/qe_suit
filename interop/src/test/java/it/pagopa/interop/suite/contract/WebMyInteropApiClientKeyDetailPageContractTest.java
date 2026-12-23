package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.bff.client.infrastructure.BffClientRestClient;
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
import it.pagopa.interop.generated.openapi.clients.bff.model.PublicKey;
import it.pagopa.interop.web.client_management.infrastructure.page.MyInteropApiClientKeyDetailPage;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientDeleteConfirmationDialog;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientKeyGeneralInfoSection;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.infrastructure.config.suit.component.BreadcrumbItem;
import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import it.pagopa.utils.jwt.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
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
public class WebMyInteropApiClientKeyDetailPageContractTest {

    private static final Tenant TENANT = Tenant.COMUNE_DI_MILANO;
    private static final String KEY_NAME = "Chiave di test";
    private static final List<String> EXPECTED_BREADCRUMB_LABELS = List.of(
            "Gestione dei client",
            "Client Interoperabilità",
            "Gestisci client Interoperabilità",
            "Gestisci chiave"
    );
    private static final String CLIENTS_LIST_PATH = "/gestione-client/api-interop";
    private static final String DOWNLOAD_BUTTON_LABEL = "Scarica";
    private static final String DELETE_BUTTON_LABEL = "Elimina";
    private static final String GENERAL_INFO_SECTION_TITLE = "Informazioni generali";
    private static final String CREATION_DATE_LABEL = "Data di creazione";
    private static final String UPLOADER_LABEL = "Caricata da";
    private static final String KID_LABEL = "ID della chiave (kid)";
    private static final String CLIENT_ID_LABEL = "ID del client (clientId)";
    private static final String COPY_ARIA_LABEL = "Copia";
    private static final String TECHNICAL_DOC_LINK_LABEL = "Vai alla documentazione tecnica";
    private static final String TECHNICAL_DOC_URL =
            "https://developer.pagopa.it/pdnd-interoperabilita/guides/manuale-operativo-pdnd-interoperabilita/v1.0"
                    + "/riferimenti-tecnici/client-e-materiale-crittografico/operazioni";
    private static final String DELETE_DIALOG_TITLE = "Conferma cancellazione chiave pubblica";
    private static final String DELETE_DIALOG_DESCRIPTION =
            "Cliccando su \"conferma\" si cancellerà la chiave pubblica relativa a questo operatore. "
                    + "NB: tutti i servizi che utilizzano questa chiave non potranno più accedere al servizio dell'erogatore. "
                    + "Se non sei sicuro, scarica e salva la tua chiave pubblica prima di cancellarla";
    private static final String CANCEL_BUTTON_LABEL = "Annulla";
    private static final String CONFIRM_BUTTON_LABEL = "Conferma";
    private static final DateTimeFormatter ITALIAN_DATE =
            DateTimeFormatter.ofPattern("dd MMMM uuuu", Locale.ITALIAN);

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final BffClientRestClient bffClientRestClient;
    private final CurrentChannel<Channel> currentChannel;
    private final AuthSession authSession;
    private final Environment environment;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        User admin = User.getTenantAdmin(TENANT);
        Fixture fixture = prepareFixture(admin);
        return webContractValidator
                .as(admin, TENANT)
                .on(MyInteropApiClientKeyDetailPage.class, fixture.clientId(), fixture.keyId())
                .tests(contractScenario(fixture));
    }

    private Stream<WebScenario<MyInteropApiClientKeyDetailPage>> contractScenario(Fixture fixture) {
        return Stream.of(
                new WebScenario<>(
                        "My Interop API client key detail page shows the expected copies, metadata, actions and delete confirmation dialog",
                        page -> {
                        },
                        page -> assertSoftly(softly -> {
                            assertNavigationAndHeader(page, fixture, softly);
                            assertGeneralInfoSection(page, fixture, softly);
                            assertDeleteConfirmationDialog(page, fixture, softly);
                        })
                )
        );
    }

    private Fixture prepareFixture(User admin) {
        Channel previous = currentChannel.getCurrentChannel();
        interopJourney.switchChannel(Channel.BFF);
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            Client client = interopJourney
                    .withConsumer(TENANT, UserRole.ADMIN)
                    .createClient(clientConfig -> clientConfig
                            .name(RandomUtils.randomAlphanumericName("client"))
                            .description("Descrizione del client di test")
                            .kind(ClientKind.API)
                            .users(UserRef.of(admin, TENANT))
                            .keys(List.of(key -> key.randomClientKey().name(KEY_NAME)))
                    )
                    .get(Client.class);

            String keyId = keyIdOf(client);
            PublicKey registeredKey = bffClientRestClient
                    .getClientKey(client.getId(), keyId)
                    .withPolling(PollingStrategy.UNTIL_SUCCESS)
                    .get();

            assertThat(registeredKey.getUser())
                    .as("Public key uploader returned by BFF")
                    .isNotNull();

            ZoneId browserZone = ZoneId.of(environment.getProperty(
                    "interop.web.contract.browser-zone", ZoneId.systemDefault().getId()
            ));
            String creationDate = ITALIAN_DATE.format(
                    OffsetDateTime.parse(registeredKey.getCreatedAt()).atZoneSameInstant(browserZone)
            );
            String uploader = registeredKey.getUser().getName() + " " + registeredKey.getUser().getFamilyName();

            return new Fixture(client.getId().toString(), keyId, KEY_NAME, creationDate, uploader);
        } finally {
            interopJourney.switchChannel(previous);
        }
    }

    private void assertNavigationAndHeader(
            MyInteropApiClientKeyDetailPage page,
            Fixture fixture,
            SoftAssertions softly
    ) {
        page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
        WebNavigationAssertions.isActionLinkAbsent("Torna alla lista dei client", softly);

        List<BreadcrumbItem> breadcrumbItems = page.breadcrumbs().items();
        softly.assertThat(breadcrumbItems.stream().map(BreadcrumbItem::read).toList())
                .as("Breadcrumbs should be present and in the correct order")
                .containsExactlyElementsOf(EXPECTED_BREADCRUMB_LABELS);

        assertBreadcrumbLinkTarget(breadcrumbItems, "Client Interoperabilità", CLIENTS_LIST_PATH, softly);
        assertBreadcrumbLinkTarget(breadcrumbItems, "Gestisci client Interoperabilità", fixture.clientPath(), softly);

        softly.assertThat(page.title().exists(FindPolicy.VISIBLE))
                .as("Page title should be visible")
                .isTrue();
        softly.assertThat(page.title().read())
                .as("The page title must be correct")
                .isEqualTo(fixture.keyName());

        softly.assertThat(page.downloadButton().exists(FindPolicy.VISIBLE))
                .as("Download button should be visible")
                .isTrue();
        softly.assertThat(page.downloadButton().isDisabled())
                .as("Download button should be enabled")
                .isFalse();
        softly.assertThat(page.downloadButton().read().trim())
                .as("Download button copy")
                .isEqualTo(DOWNLOAD_BUTTON_LABEL);

        softly.assertThat(page.deleteButton().exists(FindPolicy.VISIBLE))
                .as("Delete button should be visible")
                .isTrue();
        softly.assertThat(page.deleteButton().isDisabled())
                .as("Delete button should be enabled")
                .isFalse();
        softly.assertThat(page.deleteButton().read().trim())
                .as("Delete button copy")
                .isEqualTo(DELETE_BUTTON_LABEL);
    }

    private void assertGeneralInfoSection(
            MyInteropApiClientKeyDetailPage page,
            Fixture fixture,
            SoftAssertions softly
    ) {
        ClientKeyGeneralInfoSection info = page.generalInfoSection();
        PollingUtils.pollUntil(
                () -> info.heading().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "General info section did not load within the expected time"
        );

        softly.assertThat(info.exists(FindPolicy.VISIBLE))
                .as("General info section should be visible")
                .isTrue();
        softly.assertThat(info.heading().exists(FindPolicy.VISIBLE))
                .as("General info section heading should be visible")
                .isTrue();
        softly.assertThat(info.heading().read().trim())
                .as("General info section heading copy")
                .isEqualTo(GENERAL_INFO_SECTION_TITLE);
        softly.assertThat(info.rows())
                .as("General info section rows count")
                .hasSize(4);

        assertInfoRow(info, CREATION_DATE_LABEL, fixture.creationDate(), false, softly);
        assertInfoRow(info, UPLOADER_LABEL, fixture.uploader(), false, softly);
        assertInfoRow(info, KID_LABEL, fixture.keyId(), true, softly);
        assertInfoRow(info, CLIENT_ID_LABEL, fixture.clientId(), true, softly);

        softly.assertThat(info.documentationLink().exists(FindPolicy.VISIBLE))
                .as("Technical documentation link should be visible")
                .isTrue();
        softly.assertThat(info.documentationLink().exists(FindPolicy.CLICKABLE))
                .as("Technical documentation link should be clickable")
                .isTrue();
        softly.assertThat(info.documentationLink().read().trim())
                .as("Technical documentation link copy")
                .isEqualTo(TECHNICAL_DOC_LINK_LABEL);
        softly.assertThat(info.documentationLink().getHref())
                .as("Technical documentation link destination")
                .isEqualTo(TECHNICAL_DOC_URL);
        info.documentationLink().get(FindPolicy.VISIBLE).ifPresent(link ->
                softly.assertThat(link.getAttributes())
                        .as("Technical documentation link should open in a new tab")
                        .containsEntry("target", "_blank")
        );
    }

    private void assertDeleteConfirmationDialog(
            MyInteropApiClientKeyDetailPage page,
            Fixture fixture,
            SoftAssertions softly
    ) {
        ClientDeleteConfirmationDialog dialog = page.deleteConfirmationDialog();
        softly.assertThat(dialog.exists(FindPolicy.PRESENT))
                .as("Delete confirmation dialog should not be present initially")
                .isFalse();

        page.deleteButton().click();
        PollingUtils.pollUntil(
                () -> dialog.exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "Delete confirmation dialog did not open after clicking 'Elimina'"
        );

        softly.assertThat(dialog.exists(FindPolicy.VISIBLE))
                .as("Delete confirmation dialog should be visible")
                .isTrue();
        softly.assertThat(dialog.title().exists(FindPolicy.VISIBLE))
                .as("Delete confirmation dialog title should be visible")
                .isTrue();
        softly.assertThat(dialog.title().read().trim())
                .as("Delete confirmation dialog title copy")
                .isEqualTo(DELETE_DIALOG_TITLE);
        softly.assertThat(dialog.description().exists(FindPolicy.VISIBLE))
                .as("Delete confirmation dialog description should be visible")
                .isTrue();
        softly.assertThat(dialog.description().read().trim())
                .as("Delete confirmation dialog description copy")
                .isEqualTo(DELETE_DIALOG_DESCRIPTION);

        softly.assertThat(dialog.cancelButton().exists(FindPolicy.VISIBLE))
                .as("Delete confirmation dialog cancel button should be visible")
                .isTrue();
        softly.assertThat(dialog.cancelButton().isDisabled())
                .as("Delete confirmation dialog cancel button should be enabled")
                .isFalse();
        softly.assertThat(dialog.cancelButton().read().trim())
                .as("Delete confirmation dialog cancel button copy")
                .isEqualTo(CANCEL_BUTTON_LABEL);

        softly.assertThat(dialog.confirmBtn().exists(FindPolicy.VISIBLE))
                .as("Delete confirmation dialog confirm button should be visible")
                .isTrue();
        softly.assertThat(dialog.confirmBtn().isDisabled())
                .as("Delete confirmation dialog confirm button should be enabled")
                .isFalse();
        softly.assertThat(dialog.confirmBtn().read().trim())
                .as("Delete confirmation dialog confirm button copy")
                .isEqualTo(CONFIRM_BUTTON_LABEL);

        dialog.cancelButton().click();
        PollingUtils.pollUntil(
                () -> !dialog.exists(FindPolicy.PRESENT),
                Boolean::booleanValue,
                "Delete confirmation dialog did not close after clicking 'Annulla'"
        );

        softly.assertThat(page.title().exists(FindPolicy.VISIBLE))
                .as("Page title should remain visible after dismissing delete dialog")
                .isTrue();
        softly.assertThat(page.title().read())
                .as("Page title should remain unchanged after dismissing delete dialog")
                .isEqualTo(fixture.keyName());
    }

    private void assertInfoRow(
            ClientKeyGeneralInfoSection info,
            String expectedLabel,
            String expectedValue,
            boolean checkCopyButton,
            SoftAssertions softly
    ) {
        var rowOpt = info.findRowByLabel(expectedLabel);
        softly.assertThat(rowOpt)
                .as("General info row with label '%s' should be present", expectedLabel)
                .isPresent();
        rowOpt.ifPresent(row -> {
            softly.assertThat(row.label().read().trim())
                    .as("General info row label for '%s'", expectedLabel)
                    .isEqualTo(expectedLabel);
            softly.assertThat(row.value().read().trim())
                    .as("General info row value for '%s'", expectedLabel)
                    .isEqualTo(expectedValue);
            if (checkCopyButton) {
                softly.assertThat(row.copyButton().exists(FindPolicy.VISIBLE))
                        .as("Copy button for '%s' should be visible", expectedLabel)
                        .isTrue();
                softly.assertThat(row.copyButton().isDisabled())
                        .as("Copy button for '%s' should be enabled", expectedLabel)
                        .isFalse();
                row.copyButton().get(FindPolicy.VISIBLE).ifPresent(button ->
                        softly.assertThat(button.getAttributes())
                                .as("Copy button aria-label for '%s'", expectedLabel)
                                .containsEntry("aria-label", COPY_ARIA_LABEL)
                );
            } else {
                softly.assertThat(row.copyButton().exists(FindPolicy.PRESENT))
                        .as("Copy button for '%s' should not be present", expectedLabel)
                        .isFalse();
            }
        });
    }

    private void assertBreadcrumbLinkTarget(
            List<BreadcrumbItem> items,
            String label,
            String expectedPathSuffix,
            SoftAssertions softly
    ) {
        var itemOpt = items.stream()
                .filter(item -> label.equals(item.read().trim()))
                .findFirst();
        softly.assertThat(itemOpt)
                .as("Breadcrumb item '%s' should be present", label)
                .isPresent();
        itemOpt.ifPresent(item -> {
            softly.assertThat(item.link().exists(FindPolicy.VISIBLE))
                    .as("Breadcrumb link '%s' should be visible", label)
                    .isTrue();
            var link = item.link().get(FindPolicy.VISIBLE).orElseThrow();
            URI actual = URI.create(link.getLocation().getUrl())
                    .resolve(link.getAttributes().get("href"));
            URI expected = URI.create(
                    environment.getRequiredProperty("interop.web.base-url").replaceFirst("/+$", "")
                            + expectedPathSuffix);
            softly.assertThat(actual)
                    .as("Breadcrumb link '%s' destination", label)
                    .isEqualTo(expected);
        });
    }

    @SneakyThrows
    private static String keyIdOf(Client client) {
        return JwtUtils.calculateKidFromPublicKey(client.getLastKey().pair().getPublic());
    }

    private record Fixture(String clientId, String keyId, String keyName, String creationDate, String uploader) {
        String clientPath() {
            return CLIENTS_LIST_PATH + "/" + clientId;
        }
    }
}

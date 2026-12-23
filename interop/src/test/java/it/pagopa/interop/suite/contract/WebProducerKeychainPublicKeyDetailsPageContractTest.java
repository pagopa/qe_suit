package it.pagopa.interop.suite.contract;

import it.pagopa.interop.web.infrastructure.suit.utils.WebNavigationAssertions;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.bff.producer_keychain.infrastructure.BffProducerKeychainRestClient;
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
import it.pagopa.interop.common.producer_keychain.domain.ProducerKeychainRef;
import it.pagopa.interop.generated.openapi.clients.bff.model.PublicKey;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerKeychainPublicKeyDetailsPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.infrastructure.config.suit.component.BreadcrumbItem;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class WebProducerKeychainPublicKeyDetailsPageContractTest {
    private static final Tenant TENANT = Tenant.COMUNE_DI_MILANO;
    private static final User ADMIN = User.getTenantAdmin(TENANT);
    private static final String PROVIDE = "/erogazione";
    private static final String KEYCHAINS = PROVIDE + "/portachiavi";
    private static final List<String> EXPECTED_BREADCRUMBS = List.of(
            "Erogazione",
            "Portachiavi erogatore",
            "Gestisci portachiavi",
            "Gestisci chiave"
    );
    private static final String KID_LABEL = "ID della chiave (kid)";
    private static final String DOCUMENTATION_BASE =
            "https://developer.pagopa.it/pdnd-interoperabilita/guides/manuale-operativo-pdnd-interoperabilita/v1.0";
    private static final String TECHNICAL_GUIDE =
            "/riferimenti-tecnici/client-e-materiale-crittografico/operazioni";
    private static final DateTimeFormatter ITALIAN_DATE =
            DateTimeFormatter.ofPattern("dd MMMM uuuu", Locale.ITALIAN);

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final ProducerKeychainFactory keychainFactory;
    private final ProducerKeychainUseCase keychainUseCase;
    private final BffProducerKeychainRestClient keychainRestClient;
    private final CurrentChannel<Channel> currentChannel;
    private final AuthSession authSession;
    private final Environment environment;

    private final String keyName = "producer-key-" + UUID.randomUUID();
    private ProducerKeychainRef createdKeychain;
    private String createdKeyId;

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> producerKeychainPublicKeyDetailsPageContract() {
        Fixture fixture = prepareFixture();
        WebScenario<ProducerKeychainPublicKeyDetailsPage> scenario = new WebScenario<>(
                "Dettaglio chiave pubblica: elementi e testi allo stato iniziale",
                page -> {},
                page -> assertInitialState(page, fixture)
        );
        return webContractValidator.as(ADMIN, TENANT)
                .on(ProducerKeychainPublicKeyDetailsPage.class, fixture.keychainId(), fixture.keyId())
                .tests(Stream.of(scenario));
    }

    private Fixture prepareFixture() {
        Channel previous = currentChannel.getCurrentChannel();
        interopJourney.switchChannel(Channel.BFF);
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            interopJourney.withProducer(TENANT, UserRole.ADMIN);
            ProducerKeychainRef keychainRef = keychainUseCase.createProducerKeychain(
                    keychainFactory.creationCommand(List.of(ADMIN.getUserId()))).getRef();
            createdKeychain = keychainRef;
            keychainUseCase.createProducerKey(keychainRef, keychainFactory.keyCreationCommand().name(keyName));
            String keyId = findFixtureKey(keychainRef).getKeyId();
            createdKeyId = keyId;
            PublicKey registered = keychainRestClient.getProducerKey(keychainRef.id(), keyId)
                    .withPolling(PollingStrategy.UNTIL_SUCCESS).get();
            assertThat(registered.getIsOrphan()).as("La chiave della fixture non deve essere orfana").isFalse();
            var uploader = registered.getUser();
            assertThat(uploader).as("Autore della chiave restituito dalla BFF").isNotNull();

            ZoneId browserZone = ZoneId.of(environment.getProperty(
                    "interop.web.contract.browser-zone", ZoneId.systemDefault().getId()));
            String creationDate = ITALIAN_DATE.format(
                    OffsetDateTime.parse(registered.getCreatedAt()).atZoneSameInstant(browserZone));
            return new Fixture(keychainRef.id().toString(), keyId, keyName, creationDate,
                    uploader.getName() + " " + uploader.getFamilyName());
        } finally {
            interopJourney.switchChannel(previous);
        }
    }

    private PublicKey findFixtureKey(ProducerKeychainRef keychainRef) {
        var matches = PollingUtils.pollUntil(
                () -> keychainRestClient.getProducerKeys(keychainRef.id(), 0, 2)
                        .withPolling(PollingStrategy.UNTIL_SUCCESS).get().getKeys().stream()
                        .filter(key -> keyName.equals(key.getName()))
                        .toList(),
                keys -> !keys.isEmpty(),
                "Chiave della fixture non ancora disponibile nel portachiavi " + keychainRef.id());
        assertThat(matches).as("Chiavi nel portachiavi della fixture con nome %s", keyName).hasSize(1);
        PublicKey key = matches.get(0);
        assertThat(key.getKeyId()).as("KID della chiave della fixture").isNotBlank();
        return key;
    }

    private void assertInitialState(ProducerKeychainPublicKeyDetailsPage page, Fixture fixture) {
        page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
        WebNavigationAssertions.isActionLinkAbsent("Torna ai tuoi portachiavi");

        assertThat(page.pageTitle().read())
                .as("Titolo del dettaglio della chiave caricata")
                .isEqualTo(fixture.keyName());
        assertThat(page.breadcrumbs().items().stream().map(BreadcrumbItem::read).toList())
                .as("Voci del breadcrumb nell'ordine atteso")
                .containsExactlyElementsOf(EXPECTED_BREADCRUMBS);
        var breadcrumbLinks = page.breadcrumbs().links();
        assertThat(breadcrumbLinks).as("Solo le prime tre voci del breadcrumb sono link").hasSize(3);
        var breadcrumbTargets = breadcrumbLinks.stream()
                .map(link -> link.get(FindPolicy.VISIBLE).orElseThrow())
                .map(link -> java.net.URI.create(link.getLocation().getUrl())
                        .resolve(link.getAttributes().get("href")))
                .toList();
        String webBase = environment.getRequiredProperty("interop.web.base-url").replaceFirst("/+$", "");
        assertThat(breadcrumbTargets).as("Destinazioni dei link del breadcrumb")
                .containsExactly(java.net.URI.create(webBase + PROVIDE),
                        java.net.URI.create(webBase + KEYCHAINS),
                        java.net.URI.create(webBase + fixture.keychainPath()));
        assertThat(visibleElements(page.pageTitle(), "Titolo principale")).hasSize(1);
        assertThat(visibleElements(page.headerActions(), "Azioni nell'intestazione"))
                .extracting(WebPresentationElement::getText)
                .containsExactlyInAnyOrder("Scarica", "Elimina");
        assertThat(page.orphanWarning().exists(FindPolicy.PRESENT)).as("Presenza dell'avviso di chiave orfana").isFalse();
        assertThat(page.deleteDialog().exists(FindPolicy.PRESENT)).as("Dialogo di eliminazione aperto inizialmente").isFalse();

        var info = page.generalInfoSection();
        assertThat(visibleElements(info, "Sezione informazioni generali")).hasSize(1);
        assertThat(info.heading().read()).as("Titolo della sezione").isEqualTo("Informazioni generali");
        assertThat(info.editableFields().exists(FindPolicy.PRESENT)).as("Presenza di campi modificabili nei metadati").isFalse();
        var expectedRows = Map.of("Data creazione", fixture.creationDate(),
                "Caricato da", fixture.uploader(), KID_LABEL, fixture.keyId());
        var rows = new ArrayList<>(info.rows());
        assertThat(rows).as("Numero di coppie etichetta/valore").hasSize(expectedRows.size());
        assertThat(rows).extracting(row -> row.label().read())
                .as("Etichette dei metadati")
                .containsExactlyInAnyOrderElementsOf(expectedRows.keySet());
        for (var row : rows) {
            String label = row.label().read();
            assertThat(row.value().read()).as("Valore del metadato '%s'", label).isEqualTo(expectedRows.get(label));
            if (KID_LABEL.equals(label)) {
                var copy = visibleElements(row.action(), "Pulsante di copia nella riga KID");
                assertThat(copy).hasSize(1);
                assertThat(copy.get(0).getAttributes()).containsEntry("aria-label", "Copia");
            }
        }
        assertThat(visibleElements(info.buttons(), "Pulsanti nella sezione Informazioni generali")).hasSize(1);
        assertExternalLink(info.documentationLink(), "Link alla documentazione tecnica", "Vai alla documentazione tecnica", TECHNICAL_GUIDE);
    }

    @AfterEach
    void cleanUpFixture() {
        if (createdKeychain == null) {
            return;
        }

        Channel previous = currentChannel.getCurrentChannel();
        interopJourney.switchChannel(Channel.BFF);
        try (AuthSession.Snapshot ignored = authSession.snapshot()) {
            interopJourney.withProducer(TENANT, UserRole.ADMIN);
            List<String> keyIds = createdKeyId != null
                    ? List.of(createdKeyId)
                    : keychainRestClient.getProducerKeys(createdKeychain.id(), 0, 2)
                            .withPolling(PollingStrategy.UNTIL_SUCCESS).get().getKeys().stream()
                            .filter(key -> keyName.equals(key.getName()))
                            .map(PublicKey::getKeyId)
                            .toList();
            for (String keyId : keyIds) {
                keychainRestClient.deleteProducerKey(createdKeychain.id(), keyId)
                        .withPolling(PollingStrategy.UNTIL_SUCCESS).get();
            }
            keychainUseCase.deleteProducerKeychain(createdKeychain);
        } finally {
            interopJourney.switchChannel(previous);
        }
    }

    private void assertExternalLink(Component links, String description, String copy, String path) {
        var elements = visibleElements(links, description);
        assertThat(elements).as("%s: unico link", description).hasSize(1);
        var link = elements.get(0);
        assertThat(link.getText()).as("%s: copy", description).isEqualTo(copy);
        assertThat(link.getAttributes().get("href"))
                .as("%s: destinazione", description)
                .isEqualTo(DOCUMENTATION_BASE + path);
        assertThat(link.getAttributes()).as("%s: apertura in nuova scheda", description)
                .containsEntry("target", "_blank");
    }

    private static List<WebPresentationElement> visibleElements(Component component, String description) {
        return component.getAll(FindPolicy.VISIBLE)
                .orElseThrow(() -> new AssertionError(description + ": impossibile leggere gli elementi visibili"));
    }

    private record Fixture(String keychainId, String keyId, String keyName, String creationDate, String uploader) {
        String keychainPath() {
            return KEYCHAINS + "/" + keychainId;
        }
    }
}

package it.pagopa.interop.suite.contract.agreement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.infrastructure.suit.mocking.ApiMockTestContext;
import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.frontend.e2e.framework.web.mocking.MockingEngine;
import it.pagopa.interop.common.kernel.domain.Tenant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;
import org.springframework.mock.env.MockEnvironment;

import static it.frontend.e2e.framework.web.mocking.MockingEngine.Action.BLOCK;
import static it.frontend.e2e.framework.web.mocking.MockingEngine.Action.MOCK;
import static it.frontend.e2e.framework.web.mocking.MockingEngine.Action.OUT_OF_SCOPE;
import static it.pagopa.interop.suite.contract.agreement.WebConsumerAgreementVersionAlertsContractTest.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Fast configuration/consistency checks; does not launch Spring Boot or a browser. */
class WebConsumerAgreementVersionAlertsFixtureTest {

    private static final String ORIGIN = "https://fixture.example.invalid:8443";
    private static final String BFF = ORIGIN + "/bff";
    private static final String AGREEMENT_URL = BFF + "/agreements/" + AGREEMENT_ID;
    private static final String DESCRIPTOR_URL = BFF + "/catalog/eservices/" + ESERVICE_ID + "/descriptor/";
    private static final String NOTIFICATION_URL = BFF + "/inAppNotifications/markAsReadByEntityId/" + AGREEMENT_ID;
    private static final String PURPOSE_URL = BFF + "/consumers/purposes";
    private static final String CONSUMER_ID = Tenant.COMUNE_DI_MILANO.getOrganizationId().toString();
    private static final String PRODUCER_ID = Tenant.PAGO_PA.getOrganizationId().toString();
    private static final String PURPOSE_QUERY = "?eservicesIds=" + ESERVICE_ID + "&offset=0&producersIds=" + PRODUCER_ID + "&limit=50";
    private static final ObjectMapper JSON = new ObjectMapper();

    static Stream<Arguments> scenarios() {
        return Stream.of(
                Arguments.of(ArchivingDescriptorMock.class, "1", "DESCRIPTOR", "PUBLISHED"),
                Arguments.of(ArchivingEServiceMock.class, "1", "ESERVICE", "ARCHIVING"),
                Arguments.of(ArchivingEServiceLatestVersionMock.class, "2", "ESERVICE", "ARCHIVING"),
                Arguments.of(ArchivingDescriptorAndEServiceMock.class, "1", "DESCRIPTOR", "ARCHIVING"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void scenarioFixturesAreCoherentAndMatchedByTheRealEngine(
            Class<? extends ApiMockScenario> scenario, String linkedVersion, String archivingScope, String activeState) throws Exception {
        var configuration = load(scenario);
        var engine = new MockingEngine(configuration);
        var agreement = read(engine, "GET", AGREEMENT_URL, "agreement-detail");
        String linkedId = linkedVersion.equals("1") ? DESCRIPTOR_V1_ID : DESCRIPTOR_V2_ID;
        String linkedRule = "descriptor-v" + linkedVersion;
        var descriptor = read(engine, "GET", DESCRIPTOR_URL + linkedId, linkedRule);
        var activeDescriptor = linkedVersion.equals("2") ? descriptor
                : read(engine, "GET", DESCRIPTOR_URL + DESCRIPTOR_V2_ID, "descriptor-v2");

        assertThat(agreement.path("id").asText()).isEqualTo(AGREEMENT_ID);
        assertThat(agreement.path("state").asText()).isEqualTo("ACTIVE");
        assertThat(agreement.path("consumer").path("id").asText()).isEqualTo(CONSUMER_ID);
        assertThat(agreement.path("producer").path("id").asText()).isEqualTo(PRODUCER_ID);
        assertThat(agreement.path("descriptorId").asText()).isEqualTo(linkedId);
        assertThat(agreement.path("eservice").path("version").asText()).isEqualTo(linkedVersion);
        assertThat(agreement.path("eservice").path("id").asText()).isEqualTo(ESERVICE_ID);
        assertThat(descriptor.path("id").asText()).isEqualTo(linkedId);
        assertThat(descriptor.path("version").asText()).isEqualTo(linkedVersion);
        assertThat(descriptor.path("state").asText()).isEqualTo("ARCHIVING");
        assertThat(descriptor.path("archivingSchedule").path("scope").asText()).isEqualTo(archivingScope);
        assertThat(descriptor.path("archivingSchedule").path("gracePeriodDays").asInt()).isEqualTo(60);
        assertThat(descriptor.path("eservice").path("id").asText()).isEqualTo(ESERVICE_ID);
        assertThat(descriptor.path("eservice").path("isSubscribed").asBoolean()).isTrue();
        assertThat(descriptor.path("eservice").path("agreements").get(0).path("id").asText()).isEqualTo(AGREEMENT_ID);
        JsonNode active = descriptor.path("eservice").path("activeDescriptor");
        assertThat(active.path("id").asText()).isEqualTo(DESCRIPTOR_V2_ID);
        assertThat(active.path("state").asText()).isEqualTo(activeState);
        assertThat(active).isEqualTo(agreement.path("eservice").path("activeDescriptor"));
        assertThat(activeDescriptor.path("id").asText()).isEqualTo(DESCRIPTOR_V2_ID);
        assertThat(activeDescriptor.path("state").asText()).isEqualTo(activeState);
        assertThat(activeDescriptor.path("eservice").path("activeDescriptor")).isEqualTo(active);
        assertThat(activeDescriptor.path("eservice").path("descriptors"))
                .isEqualTo(descriptor.path("eservice").path("descriptors"));
        assertThat(activeDescriptor.path("eservice").path("isSubscribed").asBoolean())
                .isEqualTo(linkedVersion.equals("2"));
        if (activeState.equals("ARCHIVING")) {
            assertThat(activeDescriptor.path("archivingSchedule").path("scope").asText()).isEqualTo("ESERVICE");
            assertThat(active.path("archivableOn").asText())
                    .isEqualTo(activeDescriptor.path("archivingSchedule").path("archivableOn").asText());
        } else {
            assertThat(activeDescriptor.has("archivingSchedule")).isFalse();
        }

        // The purpose query is intentionally sent in a different order than in the Java declaration.
        JsonNode purposes = read(engine, "GET", PURPOSE_URL + PURPOSE_QUERY, "agreement-purposes");
        assertThat(purposes.path("results").isArray()).isTrue();
        assertThat(purposes.path("results").size()).isZero();
        assertThat(purposes.path("pagination").path("totalCount").asInt()).isZero();
        for (String kind : new String[]{"certified", "declared", "verified"}) {
            JsonNode attributes = read(engine, "GET", BFF + "/tenants/" + CONSUMER_ID + "/attributes/" + kind,
                    "tenant-" + kind + "-attributes");
            assertThat(attributes.path("attributes").isArray()).isTrue();
            assertThat(attributes.path("attributes").size()).isZero();
        }
        var notification = engine.decide("POST", NOTIFICATION_URL);
        assertThat(notification.action()).isEqualTo(MOCK);
        assertThat(notification.ruleId()).isEqualTo("mark-agreement-notifications-read");
        assertThat(notification.response().status()).isEqualTo(204);
        assertThat(notification.response().body()).isEmpty();
        engine.completed("POST", notification);

        assertThat(configuration.mocks().stream().filter(MockConfiguration.Rule::required)
                .map(MockConfiguration.Rule::id).toList())
                .containsExactlyInAnyOrder("agreement-detail", linkedRule);
        // Catalog bootstrap and non-BFF navigation remain outside the mocked paths.
        assertThat(engine.decide("GET", BFF + "/catalog/eservices?offset=0&limit=10").action()).isEqualTo(OUT_OF_SCOPE);
        assertThat(engine.decide("GET", ORIGIN + "/ui/it/fruizione/richieste/" + AGREEMENT_ID).action()).isEqualTo(OUT_OF_SCOPE);
        engine.verify();
    }

    @Test
    void unexpectedRequestsCannotEscapeTheConfiguredScope() {
        var engine = new MockingEngine(load(ArchivingDescriptorMock.class));
        var upgrade = engine.decide("POST", AGREEMENT_URL + "/upgrade");
        assertThat(upgrade.action()).isEqualTo(BLOCK);
        assertThat(upgrade.ruleId()).isEqualTo("no-agreement-upgrade");
        assertThat(engine.journal()).anyMatch(entry -> "FORBIDDEN".equals(entry.outcome())
                && "no-agreement-upgrade".equals(entry.ruleId()));
        // A different operation is not accidentally included by a common URL prefix.
        assertThat(engine.decide("DELETE", AGREEMENT_URL).action()).isEqualTo(OUT_OF_SCOPE);
        assertThat(engine.decide("GET", AGREEMENT_URL + "/unrelated").action()).isEqualTo(OUT_OF_SCOPE);
        assertThat(engine.decide("GET", DESCRIPTOR_URL + "19941000-0000-4000-8000-000000000099").action()).isEqualTo(BLOCK);
        assertThat(engine.decide("GET", PURPOSE_URL + PURPOSE_QUERY.replace("limit=50", "limit=10")).action()).isEqualTo(BLOCK);
        assertThat(engine.decide("POST", NOTIFICATION_URL + "-unexpected").action()).isEqualTo(BLOCK);
        assertThatThrownBy(engine::verify).isInstanceOf(AssertionError.class);
    }

    @Test
    void baseUrlComesFromTheProfileOrExplicitOverride() {
        var env = new MockEnvironment().withProperty("interop.api.base-url.bff", BFF + "/")
                .withProperty("interop.web.mock.bff-base-url", ORIGIN + "/override/");
        var config = ApiMockTestContext.configuration(ArchivingDescriptorMock.class, env::resolveRequiredPlaceholders);
        assertThat(config.scope()).anyMatch(scope -> "GET".equals(scope.method())
                && scope.pathPattern().template().equals("/override/agreements/{agreementId}"));
        assertThatThrownBy(() -> new ApiMockBuilder(s -> s).baseUrl(BFF + "?bad=true"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static MockConfiguration load(Class<? extends ApiMockScenario> scenario) {
        var environment = new MockEnvironment().withProperty("interop.api.base-url.bff", BFF + "/");
        return ApiMockTestContext.configuration(scenario, environment::resolveRequiredPlaceholders);
    }

    private static JsonNode read(MockingEngine engine, String method, String url, String expectedRule) throws Exception {
        var decision = engine.decide(method, url);
        assertThat(decision.action()).isEqualTo(MOCK);
        assertThat(decision.ruleId()).isEqualTo(expectedRule);
        assertThat(decision.response().status()).isEqualTo(200);
        engine.completed(method, decision);
        return JSON.readTree(decision.response().body());
    }
}

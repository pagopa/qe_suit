package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.frontend.e2e.framework.web.mocking.MockingEngine;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.infrastructure.suit.mocking.ApiMockTestContext;
import it.pagopa.interop.common.kernel.domain.Tenant;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardMockConfigurationTest {

    @TestFactory
    Stream<DynamicTest> dashboardFixturesBuildFromTheOpenApiContract() {
        return Stream.<Class<? extends ApiMockScenario>>of(
                PopulatedDashboardMock.class,
                DashboardNavigationMock.EServicesMock.class,
                DashboardNavigationMock.PendingAgreementsMock.class,
                DashboardNavigationMock.PendingPurposesMock.class,
                DashboardNavigationMock.ConsumersMock.class,
                DashboardNavigationMock.ReceivedPurposesMock.class,
                DashboardNavigationMock.SaturationMock.class,
                DashboardNavigationMock.MonitoringMock.class,
                DashboardNavigationMock.ArchivingAgreementsMock.class,
                DashboardPaginationMock.TenResultsMock.class,
                DashboardPaginationMock.FifteenResultsMock.class,
                DashboardPaginationMock.NextPageMock.class,
                DashboardPaginationMock.ResetOffsetMock.class,
                DashboardPollingMock.class
        ).map(type -> DynamicTest.dynamicTest(type.getSimpleName(), () -> {
            var configuration = ApiMockTestContext.configuration(type, ignored -> "https://bff.example.invalid");
            assertThat(configuration.mocks())
                    .as("Fixture registers at least metrics, saturation and archiving")
                    .hasSizeGreaterThanOrEqualTo(3);
            assertThat(configuration.forbidden())
                    .filteredOn(rule -> rule.id().equals("dashboard-consumers-preview-removed"))
                    .hasSize(1);
            assertThat(configuration.mocks()).filteredOn(rule -> rule.id().equals("dashboard-metrics"))
                    .singleElement().satisfies(rule -> {
                        assertThat(rule.required()).isTrue();
                        assertThat(rule.responseCount()).isEqualTo(type == DashboardPollingMock.class ? 2 : 1);
                    });
        }));
    }
    @Test
    void overviewMetricsContainTheDistinctConsumerCount() throws Exception {
        var mapper = new ObjectMapper();
        var populated = ApiMockTestContext.configuration(PopulatedDashboardMock.class,
                ignored -> "https://bff.example.invalid");
        var empty = ApiMockTestContext.configuration(EmptyDashboardMock.class,
                ignored -> "https://bff.example.invalid");
        var populatedRule = populated.mocks().stream()
                .filter(rule -> rule.id().equals("dashboard-metrics")).findFirst().orElseThrow();
        var emptyRule = empty.mocks().stream()
                .filter(rule -> rule.id().equals("empty-dashboard-metrics")).findFirst().orElseThrow();
        var populatedMetrics = mapper.readTree(populatedRule.response().body());
        var emptyMetrics = mapper.readTree(emptyRule.response().body());

        assertThat(populatedMetrics.path("consumersWithActiveOrSuspendedAgreements").isIntegralNumber()).isTrue();
        assertThat(populatedMetrics.path("consumersWithActiveOrSuspendedAgreements").asInt()).isEqualTo(24);
        assertThat(emptyMetrics.path("consumersWithActiveOrSuspendedAgreements").isIntegralNumber()).isTrue();
        assertThat(emptyMetrics.path("consumersWithActiveOrSuspendedAgreements").asInt()).isZero();
        assertThat(populatedMetrics.has("activeAgreements")).isFalse();
        assertThat(emptyMetrics.has("activeAgreements")).isFalse();
    }

    @Test
    void obsoletePreviewIsForbiddenButConsumersDestinationIsStillMocked() {
        var configuration = ApiMockTestContext.configuration(DashboardNavigationMock.ConsumersMock.class,
                ignored -> "https://bff.example.invalid");
        var engine = new MockingEngine(configuration);
        String consumersUrl = "https://bff.example.invalid/producers/dashboard/consumers";

        var preview = engine.decide("GET", consumersUrl + "?offset=0&limit=1");
        assertThat(preview.action()).isEqualTo(MockingEngine.Action.BLOCK);
        assertThat(preview.ruleId()).isEqualTo("dashboard-consumers-preview-removed");

        var destination = engine.decide("GET", consumersUrl + "?offset=0&limit=10&sortBy=NAME_ASC");
        assertThat(destination.action()).isEqualTo(MockingEngine.Action.MOCK);
        assertThat(destination.ruleId()).isEqualTo("destination-consumers");
    }

    @Test
    void securityCanLoadOwnDescriptorWithoutAllowingAnyDashboardOperation() throws Exception {
        var forbidden = ApiMockTestContext.configuration(DashboardFlowMock.ForbiddenDashboardMock.class,
                ignored -> "https://bff.example.invalid");
        var security = ApiMockTestContext.configuration(DashboardFlowMock.SecurityMonitoringTabMock.class,
                ignored -> "https://bff.example.invalid");

        assertThat(forbidden.forbidden()).hasSize(10);
        assertThat(security.forbidden()).extracting(rule -> rule.request())
                .containsExactlyInAnyOrderElementsOf(forbidden.forbidden().stream()
                        .map(rule -> rule.request()).toList());

        var descriptorRule = security.mocks().stream()
                .filter(rule -> rule.id().equals("monitoring-descriptor-3")).findFirst().orElseThrow();
        var descriptor = new ObjectMapper().readTree(descriptorRule.response().body());
        assertThat(descriptor.path("eservice").path("producer").path("id").asText())
                .isEqualTo(Tenant.COMUNE_DI_POZZALLO.getOrganizationId().toString());
        assertThat(descriptor.path("eservice").path("name").asText()).isEqualTo(DashboardMonitoringMock.SERVICE);

        var engine = new MockingEngine(security);
        // Request.path() is the OpenAPI template, not an actual HTTP request path.
        String descriptorPath = descriptorRule.request().path()
                .replace("{eserviceId}", DashboardMonitoringMock.ESERVICE_ID)
                .replace("{descriptorId}", DashboardMonitoringMock.DESCRIPTOR_ID);
        var details = engine.decide("GET", "https://bff.example.invalid" + descriptorPath);
        assertThat(details.action()).as("Own descriptor: %s", engine.journal()).isEqualTo(MockingEngine.Action.MOCK);
        assertThat(details.ruleId()).isEqualTo("monitoring-descriptor-3");

        var dashboard = engine.decide("GET", "https://bff.example.invalid/producers/dashboard");
        assertThat(dashboard.action()).isEqualTo(MockingEngine.Action.BLOCK);
        assertThat(security.forbidden().stream().map(rule -> rule.id()).toList()).contains(dashboard.ruleId());
    }

    @TestFactory
    Stream<DynamicTest> additionalDashboardFixturesBuildFromTheOpenApiContract() {
        var nested = Stream.of(DashboardMonitoringMock.class, DashboardListsMock.class,
                        DashboardFlowMock.class, DashboardPollingMock.class)
                .flatMap(type -> java.util.Arrays.stream(type.getDeclaredClasses()))
                .filter(ApiMockScenario.class::isAssignableFrom)
                .filter(type -> !java.lang.reflect.Modifier.isAbstract(type.getModifiers()))
                .map(type -> type.asSubclass(ApiMockScenario.class));
        return Stream.concat(Stream.<Class<? extends ApiMockScenario>>of(
                        DashboardMonitoringMock.class, EmptyDashboardMock.class), nested)
                .map(type -> DynamicTest.dynamicTest(type.getSimpleName(), () -> {
                    var configuration = ApiMockTestContext.configuration(type, ignored -> "https://bff.example.invalid");
                    assertThat(configuration.mocks().size() + configuration.forbidden().size()).isPositive();
                }));
    }
}

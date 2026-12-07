package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.infrastructure.suit.mocking.ApiMockTestContext;
import org.junit.jupiter.api.DynamicTest;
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
                    .as("Fixture registers at least the four dashboard operations")
                    .hasSizeGreaterThanOrEqualTo(4);
            assertThat(configuration.mocks()).filteredOn(rule -> rule.id().equals("dashboard-metrics"))
                    .singleElement().satisfies(rule -> {
                        assertThat(rule.required()).isTrue();
                        assertThat(rule.responseCount()).isEqualTo(type == DashboardPollingMock.class ? 2 : 1);
                    });
        }));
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

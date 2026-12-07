package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import it.pagopa.interop.suite.contract.mock.AgreementMock;
import it.pagopa.interop.suite.contract.mock.AgreementsEServiceMock;

import java.util.UUID;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.*;

/** Strict mock rules for origin and destination in the same browser session. */
public abstract class DashboardFlowMock extends DashboardListsMock {
    public static final String ARCHIVING_AGREEMENT_ID = stableId("archive:0").toString();
    public static final String PURPOSE_ID = stableId("purpose:Consultazione anagrafica").toString();

    protected DashboardFlowMock() { super(Kind.CONSUMERS, Mode.RENDER); }

    public static final class ConsumersToDetailMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            registerList(mock, Kind.CONSUMERS, Mode.RENDER);
            registerList(mock, Kind.CONSUMER_DETAIL, Mode.RENDER);
        }
    }

    public static final class ConsumerDetailToPurposesMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            registerList(mock, Kind.CONSUMER_DETAIL, Mode.RENDER);
            registerList(mock, Kind.PURPOSES, Mode.RENDER);
        }
    }

    public static final class SaturationToMonitoringMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            registerList(mock, Kind.SATURATION, Mode.RENDER);
            mock.include(new DashboardMonitoringMock());
        }
    }

    public static final class MonitoringToPurposesMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            mock.include(new DashboardMonitoringMock());
            registerList(mock, Kind.PURPOSES, Mode.RENDER);
        }
    }

    public static final class MonitoringSaturationToPurposesMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            descriptorSupport(mock);
            registerList(mock, Kind.MONITORING_SATURATION, Mode.RENDER);
            registerList(mock, Kind.PURPOSES, Mode.RENDER);
        }
    }

    public static final class MonitoringToArchivingMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            mock.include(new DashboardMonitoringMock());
            // The archive row selects a different descriptor; return to its monitoring context.
            mockMetrics(mock, "2", false);
            mockMonitoringSaturation(mock, "2", 0, 5, "PERCENTAGE_DESC", null, false, true);
            registerList(mock, Kind.ARCHIVING, Mode.RENDER);
        }
    }

    public static final class ArchivingToAgreementMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            descriptorSupport(mock);
            registerList(mock, Kind.ARCHIVING, Mode.RENDER);
            var agreement = new AgreementMock().id(UUID.fromString(ARCHIVING_AGREEMENT_ID))
                    .descriptorId(UUID.fromString(PREVIOUS_DESCRIPTOR_ID))
                    .eservice(new AgreementsEServiceMock().id(UUID.fromString(ESERVICE_ID)).name(SERVICE)
                            .version("2").activeDescriptor(descriptor(SERVICE, "3")));
            mock.on(GET_AGREEMENT_BY_ID).id("selected-archiving-agreement")
                    .pathParam("agreementId", ARCHIVING_AGREEMENT_ID).respondWith(agreement).mustBeCalled();
        }
    }

    public static final class PurposesToDetailMock extends DashboardFlowMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            registerList(mock, Kind.PURPOSES, Mode.RENDER);
            var purpose = purposes(false).get(0).id(UUID.fromString(PURPOSE_ID))
                    .title("Consultazione anagrafica");
            purpose.getCurrentVersion().setDailyCalls(100);
            mock.on(GET_PURPOSE).id("selected-purpose")
                    .pathParam("purposeId", PURPOSE_ID).respondWith(purpose).mustBeCalled();
        }
    }

    public static final class VersionMonitoringMock extends DashboardMonitoringMock {
        @Override public void configure(ApiMockBuilder mock) {
            super.configure(mock);
            mockMetrics(mock, "2", false);
            mockMonitoringSaturation(mock, "2", 0, 5, "PERCENTAGE_DESC", null, false, true);
        }
    }

    public static final class ForbiddenDashboardMock implements ApiMockScenario {
        @Override public void configure(ApiMockBuilder mock) {
            mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
            for (var operation : new it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation[]{
                    GET_PRODUCER_DASHBOARD, GET_PRODUCER_DASHBOARD_ARCHIVING,
                    GET_PRODUCER_DASHBOARD_SATURATION, GET_PRODUCER_DASHBOARD_CONSUMERS,
                    GET_PRODUCER_DASHBOARD_CONSUMER, GET_PRODUCER_ESERVICE_MONITORING,
                    GET_PRODUCER_ESERVICE_MONITORING_ARCHIVING, GET_PRODUCER_ESERVICE_MONITORING_SATURATION,
                    GET_PRODUCER_ESERVICE_MONITORING_ARCHIVING_AGREEMENTS,
                    GET_PRODUCER_ESERVICE_MONITORING_CONSUMER_PURPOSES}) {
                mock.on(operation).mustNotBeCalled();
            }
        }
    }
    public static final class DisabledDashboardMock extends DashboardMonitoringMock {
        @Override public void configure(ApiMockBuilder mock) {
            configureBase(mock);
            descriptorSupport(mock);
            mock.include(new ForbiddenDashboardMock());
        }
    }

}

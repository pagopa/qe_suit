package it.pagopa.interop.bff.producer_dashboard.infrastructure;

import it.pagopa.interop.generated.openapi.clients.bff.ApiClient;
import it.pagopa.interop.generated.openapi.clients.bff.api.ProducersDashboardApi;
import it.pagopa.interop.generated.openapi.clients.bff.model.*;
import it.pagopa.interop.common.producer_dashboard.domain.DashboardQuery;
import it.pagopa.infrastructure.template.RestClient;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.TestChainFactory;
import org.springframework.stereotype.Component;
import java.util.function.Function;

@Component
public class BffDashboardRestClient extends RestClient {
    private final ProducersDashboardApi api;
    private final it.pagopa.interop.generated.openapi.clients.bff.api.EservicesApi services;
    private final it.pagopa.interop.generated.openapi.clients.bff.api.PurposesApi purposes;

    public BffDashboardRestClient(TestChainFactory chainFactory, ApiClient apiClient) {
        super(chainFactory);
        api = apiClient.producersDashboard();
        services = apiClient.eservices();
        purposes = apiClient.purposes();
    }

    public TestChain<ProducerDashboard> overview(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerDashboard();
            return request.execute(Function.identity());
        }, ProducerDashboard.class);
    }

    public TestChain<MonitoringArchiving> archiving(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerDashboardArchiving();
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            return request.execute(Function.identity());
        }, MonitoringArchiving.class);
    }

    public TestChain<ProducerDashboardSaturation> saturation(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerDashboardSaturation();
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            if (query.keyword() != null) request.qQuery(query.keyword());
            if (query.sortBy() != null) request.sortByQuery(query.sortBy());
            return request.execute(Function.identity());
        }, ProducerDashboardSaturation.class);
    }

    public TestChain<ProducerDashboardConsumers> consumers(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerDashboardConsumers();
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            if (query.keyword() != null) request.qQuery(query.keyword());
            if (query.sortBy() != null) request.sortByQuery(query.sortBy());
            return request.execute(Function.identity());
        }, ProducerDashboardConsumers.class);
    }

    public TestChain<ProducerDashboardConsumer> consumerDetail(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerDashboardConsumer();
            request.consumerIdPath(query.consumerId());
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            if (query.keyword() != null) request.qQuery(query.keyword());
            if (query.sortBy() != null) request.sortByQuery(query.sortBy());
            return request.execute(Function.identity());
        }, ProducerDashboardConsumer.class);
    }

    public TestChain<ProducerEServiceMonitoring> monitoring(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerEServiceMonitoring();
            request.eserviceIdPath(query.eserviceId());
            request.descriptorIdPath(query.descriptorId());
            return request.execute(Function.identity());
        }, ProducerEServiceMonitoring.class);
    }

    public TestChain<MonitoringArchiving> versionArchiving(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerEServiceMonitoringArchiving();
            request.eserviceIdPath(query.eserviceId());
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            return request.execute(Function.identity());
        }, MonitoringArchiving.class);
    }

    public TestChain<ProducerEServiceMonitoringSaturation> consumerSaturation(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerEServiceMonitoringSaturation();
            request.eserviceIdPath(query.eserviceId());
            request.descriptorIdPath(query.descriptorId());
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            if (query.keyword() != null) request.qQuery(query.keyword());
            if (query.sortBy() != null) request.sortByQuery(query.sortBy());
            return request.execute(Function.identity());
        }, ProducerEServiceMonitoringSaturation.class);
    }

    public TestChain<ProducerEServiceMonitoringArchivingAgreements> archivingAgreements(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerEServiceMonitoringArchivingAgreements();
            request.eserviceIdPath(query.eserviceId());
            request.descriptorIdPath(query.descriptorId());
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            if (query.keyword() != null) request.qQuery(query.keyword());
            if (query.sortBy() != null) request.sortByQuery(query.sortBy());
            return request.execute(Function.identity());
        }, ProducerEServiceMonitoringArchivingAgreements.class);
    }

    public TestChain<ProducerEServiceMonitoringConsumerPurposes> consumerPurposes(DashboardQuery query) {
        return execute(() -> {
            var request = api.getProducerEServiceMonitoringConsumerPurposes();
            request.eserviceIdPath(query.eserviceId());
            request.descriptorIdPath(query.descriptorId());
            request.consumerIdPath(query.consumerId());
            request.offsetQuery(query.offset()).limitQuery(query.limit());
            if (query.keyword() != null) request.qQuery(query.keyword());
            if (query.sortBy() != null) request.sortByQuery(query.sortBy());
            if (!query.states().isEmpty()) request.statesQuery(query.states().stream().map(Enum::name).toArray(String[]::new));
            if (query.includeArchived() != null) request.includeArchivedQuery(query.includeArchived());
            return request.execute(Function.identity());
        }, ProducerEServiceMonitoringConsumerPurposes.class);
    }
    public TestChain<ProducerEServices> producerServices(int offset, int limit) {
        return execute(() -> services.getProducerEServices().offsetQuery(offset).limitQuery(limit).execute(Function.identity()), ProducerEServices.class);
    }

    public TestChain<Purposes> producerPurposes(int offset, int limit) {
        return execute(() -> purposes.getProducerPurposes().statesQuery("ACTIVE").offsetQuery(offset).limitQuery(limit).execute(Function.identity()), Purposes.class);
    }
}

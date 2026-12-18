package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.When;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.producer_dashboard.application.DashboardUseCase;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.dto.mapper.DashboardCriteriaMapper;
import lombok.RequiredArgsConstructor;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardSection.*;

@RequiredArgsConstructor
public class DashboardConsultationSteps {
    private final DashboardUseCase dashboard;
    private final DashboardCriteriaMapper criteriaMapper;
    private DashboardQuery query;
    private boolean explicitPage;

    @When("{tenant} consulta la panoramica di erogazione")
    public void overview(Tenant tenant) { select(OVERVIEW, tenant, null, null, null); }

    @When("{tenant} consulta gli e-service in fase di archiviazione")
    public void archiving(Tenant tenant) { select(ARCHIVING, tenant, null, null, null); }

    @When("{tenant} consulta la saturazione delle versioni dei propri e-service")
    public void saturation(Tenant tenant) { select(SATURATION, tenant, null, null, null); }

    @When("{tenant} consulta i fruitori dei propri e-service")
    public void consumers(Tenant tenant) { select(CONSUMERS, tenant, null, null, null); }

    @When("{tenant} consulta il dettaglio del fruitore {tenant} nella panoramica di erogazione")
    public void consumerDetail(Tenant tenant, Tenant consumer) { select(CONSUMER_DETAIL, tenant, null, null, consumer); }

    @When("{tenant} consulta il monitoraggio della versione {int} dell'e-service {dashboardEService}")
    public void monitoring(Tenant tenant, int version, EService service) { select(MONITORING, tenant, service, version, null); }

    @When("{tenant} consulta le versioni in fase di archiviazione dell'e-service {dashboardEService}")
    public void versionArchiving(Tenant tenant, EService service) { select(VERSION_ARCHIVING, tenant, service, null, null); }

    @When("{tenant} consulta i fruitori per saturazione della versione {int} dell'e-service {dashboardEService}")
    public void consumerSaturation(Tenant tenant, int version, EService service) { select(CONSUMER_SATURATION, tenant, service, version, null); }

    @When("{tenant} consulta i fruitori della versione {int} in archiviazione dell'e-service {dashboardEService}")
    public void archivingAgreements(Tenant tenant, int version, EService service) { select(ARCHIVING_AGREEMENTS, tenant, service, version, null); }

    @When("{tenant} consulta il dettaglio del fruitore {tenant} sulla versione {int} dell'e-service {dashboardEService}")
    public void consumerPurposes(Tenant tenant, Tenant consumer, int version, EService service) {
        select(CONSUMER_PURPOSES, tenant, service, version, consumer);
    }

    @When("applica i seguenti criteri alla consultazione:")
    public void criteria(DataTable table) {
        var rows = table.asMaps(String.class, String.class);
        query = criteriaMapper.apply(query(), rows);
        explicitPage |= rows.stream().anyMatch(row -> Set.of("pagina", "risultati per pagina").contains(row.get("criterio")));
        dashboard.consult(query);
    }

    public DashboardQuery query() {
        return Objects.requireNonNull(query, "No dashboard consultation has been selected");
    }

    public void verify(Consumer<DashboardSnapshot> assertion) { dashboard.verify(query(), false, assertion); }

    public void verifyRows(Consumer<DashboardSnapshot> assertion) { dashboard.verify(query(), !explicitPage, assertion); }

    public void requireSection(DashboardSection section) {
        if (query().section() != section) throw new IllegalStateException("Expected " + section + ", actual " + query.section());
    }

    private void select(DashboardSection section, Tenant producer, EService service, Integer version, Tenant consumer) {
        query = DashboardQuery.of(section, producer, service == null ? null : service.getId(),
                version == null ? null : service.getDescriptorOrThrow(version).getId(),
                consumer == null ? null : consumer.getOrganizationId());
        explicitPage = false;
        dashboard.consult(query);
    }
}

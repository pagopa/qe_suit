package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.producer_dashboard.application.*;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.dto.mapper.DashboardExpectationMapper;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardField.*;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardSection.*;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class DashboardBaselineSteps {
    private final DashboardUseCase dashboard;
    private final DashboardConsultationSteps consultation;
    private final DashboardValidator validator;
    private final DashboardExpectationMapper mapper;
    private final DashboardFixtureEvidence evidence;
    private final EntityStore entities;
    private final Map<DashboardSection, DashboardValues> baseline = new EnumMap<>(DashboardSection.class);
    private Map<UUID,DashboardValues> consumers;
    private DashboardScopeCounts scope;

    @Given("gli indicatori iniziali della panoramica di erogazione di {tenant} rilevati")
    public void overview(Tenant tenant) { capture(OVERVIEW, tenant, null); }

    @Given("il riepilogo iniziale della saturazione di {tenant} rilevato")
    public void saturation(Tenant tenant) { capture(SATURATION, tenant, null); }

    @Given("il totale iniziale degli e-service fruiti da {tenant} nella panoramica di {tenant} rilevato")
    public void detail(Tenant consumer, Tenant producer) { capture(CONSUMER_DETAIL, producer, consumer); }

    private void capture(DashboardSection section, Tenant producer, Tenant consumer) {
        baseline.put(section, dashboard.consult(DashboardQuery.of(section, producer, null, null,
                consumer == null ? null : consumer.getOrganizationId())).indicators());
    }

    @Given("i fruitori iniziali di {tenant} rilevati")
    public void consumers(Tenant producer) {
        consumers = new HashMap<>();
        dashboard.allRows(DashboardQuery.of(CONSUMERS, producer, null, null, null)).forEach(row -> {
            UUID id = (UUID) row.get(CONSUMER);
            if (consumers.put(id, row) != null) throw new AssertionError("Duplicate initial consumer " + id);
        });
    }

    @Given("i conteggi iniziali dei fruitori di {tenant} per {tenant} e {tenant} rilevati")
    public void consumerCounts(Tenant producer, Tenant first, Tenant second) { consumers(producer); }

    @Given("il numero di e-service e di finalità attive nel perimetro di {tenant} rilevato indipendentemente dagli indicatori della panoramica")
    public void scope(Tenant producer) { scope = dashboard.scopeCounts(producer); }

    @Given("{tenant} priva di e-service propri e di deleghe attive ricevute in erogazione")
    public void emptyTenant(Tenant producer) {
        assertThat(dashboard.scopeCounts(producer).allEServices()).as("Independent empty producer precondition").isZero();
    }

    @Then("gli indicatori della panoramica di erogazione presentano le seguenti variazioni:")
    public void overviewDeltas(DataTable table) { deltas(OVERVIEW, table); }

    @Then("il riepilogo della saturazione presenta le seguenti variazioni:")
    public void saturationDeltas(DataTable table) { deltas(SATURATION, table); }

    private void deltas(DashboardSection section, DataTable table) {
        consultation.requireSection(section);
        var expected = mapper.metrics(consultation.query(), table.asMaps(), "variazione");
        var initial = Objects.requireNonNull(baseline.get(section), "Missing initial indicators for " + section);
        consultation.verify(actual -> validator.deltas(initial, actual.indicators(), expected));
    }

    @Then("i conteggi per fruitore presentano le seguenti variazioni:")
    public void consumerDeltas(DataTable table) {
        consultation.requireSection(CONSUMERS);
        Objects.requireNonNull(consumers, "Missing initial consumers");
        var expected = mapper.rows(consultation.query(), table.asMaps());
        consultation.verifyRows(actual -> expected.forEach(item -> {
            UUID id = (UUID) item.identity().get(CONSUMER);
            var matching = actual.rows().stream().filter(row -> id.equals(row.get(CONSUMER))).toList();
            assertThat(matching.size()).as("Unique consumer %s", id).isLessThanOrEqualTo(1);
            var initial = consumers.getOrDefault(id, zeroConsumer(id));
            var current = matching.isEmpty() ? zeroConsumer(id) : matching.get(0);
            var values = new EnumMap<DashboardField,Object>(DashboardField.class);
            values.putAll(item.fields()); values.remove(CONSUMER);
            validator.deltas(initial, current, values);
        }));
    }

    private DashboardValues zeroConsumer(UUID id) { return DashboardValues.of(CONSUMER, id, ESERVICES_COUNT, 0, COUNTED_PURPOSES_COUNT, 0); }

    @Then("il totale dei fruitori è pari al numero di enti distinti tra i fruitori iniziali e {tenant} e {tenant}")
    public void totalConsumers(Tenant first, Tenant second) {
        consultation.requireSection(CONSUMERS);
        Set<UUID> distinct = new HashSet<>(Objects.requireNonNull(consumers, "Missing initial consumers").keySet());
        distinct.add(first.getOrganizationId()); distinct.add(second.getOrganizationId());
        consultation.verify(actual -> validator.fields(actual.indicators(), Map.of(CONSUMERS_TOTAL, distinct.size())));
    }

    @Then("il contatore dei fruitori della panoramica è pari al numero di enti distinti tra i fruitori iniziali e {tenant} e {tenant}")
    public void overviewConsumers(Tenant first, Tenant second) {
        consultation.requireSection(OVERVIEW);
        Set<UUID> distinct = new HashSet<>(Objects.requireNonNull(consumers, "Missing initial consumers").keySet());
        distinct.add(first.getOrganizationId()); distinct.add(second.getOrganizationId());
        consultation.verify(actual -> validator.fields(actual.indicators(),
                Map.of(CONSUMERS_WITH_ACTIVE_OR_SUSPENDED_AGREEMENTS, distinct.size())));
    }

    @Then("il totale degli e-service fruiti aumenta di {int} rispetto al valore iniziale")
    public void consumedDelta(int delta) {
        consultation.requireSection(CONSUMER_DETAIL);
        consultation.verify(actual -> validator.deltas(Objects.requireNonNull(baseline.get(CONSUMER_DETAIL)), actual.indicators(), Map.of(CONSUMED_ESERVICES, delta)));
    }

    @Then("la media delle finalità attive per e-service corrisponde al rapporto arrotondato a una cifra decimale tra i conteggi iniziali con {int} finalità attive e {int} e-service aggiuntivi")
    public void average(int purposes, int services) {
        consultation.requireSection(OVERVIEW);
        Objects.requireNonNull(scope, "Missing independent scope counts");
        BigDecimal expected = BigDecimal.valueOf(scope.activePurposes() + purposes)
                .divide(BigDecimal.valueOf(scope.eligibleEServices() + services), 1, RoundingMode.HALF_UP);
        consultation.verify(actual -> validator.fields(actual.indicators(), Map.of(AVERAGE_PURPOSES, expected)));
    }

    @Then("il tempo mediano di aggiornamento all'ultima versione corrisponde ai giorni tra la pubblicazione della versione {int} e l'aggiornamento della richiesta di fruizione {dashboardAgreement}")
    public void median(int version, Agreement agreement) {
        consultation.requireSection(MONITORING);
        var service = entities.getByIdOrThrow(agreement.getEserviceId(), EService.class);
        long days = ChronoUnit.DAYS.between(service.getDescriptorOrThrow(version).getPublishedAt(), evidence.upgrade(agreement.getId()));
        consultation.verify(actual -> validator.fields(actual.indicators(), Map.of(MEDIAN_UPGRADE, days)));
    }
}

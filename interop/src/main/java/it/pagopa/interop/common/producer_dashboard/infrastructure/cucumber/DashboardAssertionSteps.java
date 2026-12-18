package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.producer_dashboard.application.DashboardValidator;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.dto.mapper.DashboardExpectationMapper;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.eservice.domain.EService;
import lombok.RequiredArgsConstructor;
import java.util.*;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardField.*;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardSection.*;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class DashboardAssertionSteps {
    private final DashboardConsultationSteps consultation;
    private final DashboardExpectationMapper mapper;
    private final DashboardValidator validator;
    private final EntityStore entities;

    @Then("gli indicatori {dashboardSection} assumono i seguenti valori:")
    public void indicators(DashboardSection section, DataTable table) {
        consultation.requireSection(section);
        var expected = mapper.metrics(consultation.query(), table.asMaps(), "valore");
        consultation.verify(actual -> validator.fields(actual.indicators(), expected));
    }

    @Then("{dashboardRowCollection} sono esattamente le seguenti:")
    public void exact(DashboardSection section, DataTable table) { rows(section, table, true); }

    @Then("le seguenti {dashboardPartialCollection} corrispondono alle attese:")
    public void partial(DashboardSection section, DataTable table) { rows(section, table, false); }

    private void rows(DashboardSection section, DataTable table, boolean exact) {
        consultation.requireSection(section);
        var expected = mapper.rows(consultation.query(), table.asMaps());
        consultation.verifyRows(actual -> validator.rows(actual.rows(), expected, exact));
    }

    @Then("per gli e-service indicati le righe di archiviazione sono esattamente le seguenti:")
    public void archivingRows(DataTable table) {
        requireArchiving();
        var expected = mapper.rows(consultation.query(), table.asMaps());
        var ids = expected.stream().map(item -> item.identity().get(ESERVICE)).toList();
        consultation.verifyRows(actual -> validator.rows(actual.rows().stream().filter(row -> ids.contains(row.get(ESERVICE))).toList(), expected, true));
    }

    @Then("i seguenti e-service sono presenti o assenti nell'elenco di archiviazione:")
    public void archivingPresence(DataTable table) {
        requireArchiving();
        var expected = mapper.rows(consultation.query(), table.asMaps());
        consultation.verifyRows(actual -> expected.forEach(item -> assertThat(actual.rows().stream().anyMatch(row ->
                item.identity().entrySet().stream().allMatch(entry -> Objects.equals(row.get(entry.getKey()), entry.getValue()))))
                .as("Presence of %s", item.identity()).isEqualTo(item.present())));
    }

    private void requireArchiving() {
        if (!Set.of(ARCHIVING, VERSION_ARCHIVING).contains(consultation.query().section())) throw new IllegalStateException("Not an archiving consultation");
    }

    @Then("la distribuzione dei fruitori per versione è la seguente:")
    public void distribution(DataTable table) {
        consultation.requireSection(MONITORING);
        var expected = mapper.rows(consultation.query(), table.asMaps());
        consultation.verify(actual -> validator.rows(actual.distribution(), expected, true));
    }

    @Then("l'elenco consultato è vuoto")
    public void empty() { consultation.verifyRows(actual -> assertThat(actual.rows()).isEmpty()); }

    @Then("il numero di risultati della ricerca è {int}")
    public void count(int count) { consultation.verify(actual -> assertThat(actual.totalCount()).isEqualTo(count)); }

    @Then("le altre versioni selezionabili sono esattamente le seguenti:")
    public void otherVersions(DataTable table) {
        var expected = table.asMaps().stream().map(row -> row.get("versione")).toList();
        consultation.verify(actual -> assertThat(actual.otherVersions()).containsExactlyInAnyOrderElementsOf(expected));
    }

    @Then("{tenant} compare una sola volta nell'elenco dei fruitori")
    public void uniqueConsumer(Tenant consumer) {
        consultation.requireSection(CONSUMERS);
        consultation.verifyRows(actual -> assertThat(actual.rows().stream().filter(row -> consumer.getOrganizationId().equals(row.get(CONSUMER))).toList()).hasSize(1));
    }

    @Then("l'elenco contiene soltanto il fruitore {tenant}")
    public void onlyConsumer(Tenant consumer) {
        consultation.requireSection(CONSUMERS);
        consultation.verifyRows(actual -> assertThat(actual.rows().stream().map(row -> row.get(CONSUMER)).toList()).containsExactly(consumer.getOrganizationId()));
    }
}

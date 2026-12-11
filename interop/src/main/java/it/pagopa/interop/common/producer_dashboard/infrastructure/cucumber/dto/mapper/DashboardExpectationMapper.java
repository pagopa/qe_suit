package it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.dto.mapper;

import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.producer_dashboard.domain.*;
import it.pagopa.interop.common.producer_dashboard.infrastructure.cucumber.DashboardFixtureEvidence;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.common.purpose.domain.PurposeVersion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import static it.pagopa.interop.common.producer_dashboard.domain.DashboardField.*;

@Component
@org.springframework.context.annotation.Profile("cucumber")
@RequiredArgsConstructor
public class DashboardExpectationMapper {
    private final EntityStore entities;
    private final DashboardFixtureEvidence evidence;

    public Map<DashboardField, Object> metrics(DashboardQuery query, List<Map<String,String>> table, String column) {
        Map<DashboardField,Object> result = new EnumMap<>(DashboardField.class);
        for (var row : table) {
            DashboardField field = DashboardField.fromLabel(row.get("indicatore"));
            if (result.containsKey(field)) throw new IllegalArgumentException("Duplicate indicator " + field);
            result.put(field, value(query, field, row.get(column), row));
        }
        return result;
    }

    public List<DashboardRowExpectation> rows(DashboardQuery query, List<Map<String,String>> table) {
        return table.stream().map(row -> row(query,row)).toList();
    }

    private DashboardRowExpectation row(DashboardQuery query, Map<String,String> row) {
        Map<DashboardField,Object> fields = new EnumMap<>(DashboardField.class);
        boolean present = !row.containsKey("presente") || DashboardCriteriaMapper.yesNo(row.get("presente"));
        row.forEach((key, raw) -> {
            if (!key.equals("presente") && !"non applicabile".equals(raw)) {
                DashboardField field = DashboardField.fromLabel(key);
                fields.put(field, value(query, field, raw, row));
            }
        });
        Map<DashboardField,Object> identity = new EnumMap<>(DashboardField.class);
        for (DashboardField key : List.of(ESERVICE, VERSION, CONSUMER, AGREEMENT, PURPOSE)) {
            if (fields.containsKey(key)) identity.put(key, fields.get(key));
        }
        return new DashboardRowExpectation(identity, fields, present);
    }

    private Object value(DashboardQuery query, DashboardField field, String raw, Map<String,String> row) {
        Objects.requireNonNull(raw, "Missing value for " + field);
        return switch (field) {
            case ESERVICE -> entities.getByAliasOrThrow(raw, EService.class).getId();
            case CONSUMER -> raw.equals("assente") ? null : Tenant.fromAlias(raw).getOrganizationId();
            case AGREEMENT -> entities.getByAliasOrThrow(raw, Agreement.class).getId();
            case PURPOSE -> entities.getByAliasOrThrow(raw, Purpose.class).getId();
            case ATTRIBUTE -> raw.equals("assente") ? null : entities.getByAliasOrThrow(raw, Attribute.class).getId();
            case VERSION, SELECTED_VERSION -> raw;
            case AGREEMENT_STATE -> agreementState(raw).name();
            case PURPOSE_STATE -> DashboardCriteriaMapper.purposeState(raw).name();
            case APPROVAL_WARNING, PENDING_QUOTA_CHANGE -> DashboardCriteriaMapper.yesNo(raw);
            case ARCHIVING_DATE -> archivingDate(query, row, raw);
            case SUBMITTED_AT -> {
                if (!raw.equals("data di invio")) throw new IllegalArgumentException(raw);
                yield evidence.submission(entities.getByAliasOrThrow(row.get("fruizione"), Agreement.class).getId());
            }
            case UPDATED_AT -> purposeDate(row, raw);
            default -> raw.equals("non disponibile") ? null : new BigDecimal(raw.replace(',', '.'));
        };
    }

    private Instant archivingDate(DashboardQuery query, Map<String,String> row, String raw) {
        if (!raw.equals("data programmata")) throw new IllegalArgumentException(raw);
        EService service = row.containsKey("e-service") ? entities.getByAliasOrThrow(row.get("e-service"), EService.class)
                : entities.getByIdOrThrow(query.eserviceId(), EService.class);
        String version = row.get("versione");
        if ("tutte le versioni".equals(version)) {
            var dates = service.getDescriptors().stream().filter(v -> v.getArchivingSchedule() != null)
                    .map(v -> v.getArchivingSchedule().getArchivableOn()).distinct().toList();
            if (dates.size() != 1) throw new IllegalStateException("Expected one programmed date for whole e-service");
            return dates.get(0);
        }
        EServiceDescriptor descriptor = version == null ? service.findDescriptor(query.descriptorId()) : service.getDescriptorOrThrow(Integer.parseInt(version));
        return Objects.requireNonNull(descriptor.getArchivingSchedule(), "Missing archiving schedule").getArchivableOn();
    }

    private Instant purposeDate(Map<String,String> row, String raw) {
        if (!raw.equals("ultima modifica registrata")) throw new IllegalArgumentException(raw);
        Purpose purpose = entities.getByAliasOrThrow(row.get("finalità"), Purpose.class);
        // The BFF Purpose DTO does not expose Purpose.updatedAt (SRS D11).
        // Use the latest independently exposed version timestamp, not the dashboard response.
        return purpose.getVersions().stream().map(version -> version.getUpdatedAt() == null ? version.getCreatedAt() : version.getUpdatedAt())
                .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElseThrow();
    }

    public static AgreementState agreementState(String state) {
        return switch (state) {
            case "attiva" -> AgreementState.ACTIVE;
            case "sospesa" -> AgreementState.SUSPENDED;
            case "in bozza" -> AgreementState.DRAFT;
            case "in attesa di approvazione" -> AgreementState.PENDING;
            case "archiviata" -> AgreementState.ARCHIVED;
            default -> throw new IllegalArgumentException("Unknown agreement state: " + state);
        };
    }
}

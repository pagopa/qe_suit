package it.pagopa.interop.bff.eservice_template.infrastructure;

import it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorMapper;
import it.pagopa.interop.bff.infrastructure.mapping.BffCommonMapper;
import it.pagopa.interop.common.eservice_template.domain.*;
import it.pagopa.interop.common.infrastructure.SharedMapper;
import it.pagopa.interop.common.infrastructure.config.TestMapperConfig;
import it.pagopa.interop.common.kernel.domain.Document;
import it.pagopa.interop.common.kernel.domain.DocumentRef;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.interop.common.kernel.domain.EServiceTemplateRef;
import it.pagopa.interop.common.kernel.domain.EServiceTemplateVersionRef;
import it.pagopa.interop.common.risk_analysis.domain.RiskAnalysisForm;
import it.pagopa.interop.generated.openapi.clients.bff.model.CompactEServiceTemplateVersion;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceDoc;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceTemplateDetails;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceTemplateVersionDetails;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(
        config = TestMapperConfig.class,
        uses = {
                BffEServiceDescriptorMapper.class,
                SharedMapper.class,
                BffCommonMapper.class
        }
)
public interface BffEServiceTemplateMapper {

    @Mapping(target = "creatorId", source = "creator.id")
    @Mapping(target = "state", source = ".", qualifiedByName = "resolveTemplateState")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "versions", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "riskAnalyses", ignore = true)
    @Mapping(target = "riskAnalysis", ignore = true)
    @Mapping(target = "instances", ignore = true)
    @Mapping(target = "instance", ignore = true)
    EServiceTemplate toTemplateBase(EServiceTemplateDetails source);

    @Mapping(
            target = "version",
            expression = "java(source.getVersion() == null ? null : String.valueOf(source.getVersion()))"
    )
    @Mapping(target = "voucherLifespan", ignore = true)
    @Mapping(target = "dailyCallsPerConsumer", ignore = true)
    @Mapping(target = "dailyCallsTotal", ignore = true)
    @Mapping(target = "agreementApprovalPolicy", ignore = true)
    @Mapping(target = "attributes", ignore = true)
    @Mapping(target = "interfaceDocument", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "suspendedAt", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    @Mapping(target = "docs", expression = "java(new java.util.ArrayList<>())")
    @Mapping(target = "audience", expression = "java(new java.util.ArrayList<>())")
    @Mapping(target = "serverUrls", expression = "java(new java.util.ArrayList<>())")
    EServiceTemplateVersion toTemplateVersion(CompactEServiceTemplateVersion source);

    @Mapping(target = "version", expression = "java(source.getVersion() == null ? null : String.valueOf(source.getVersion()))")
    @Mapping(target = "interfaceDocument", expression = "java(toInterface(source.getInterface(), source.getEserviceTemplate().getId(), source.getId()))")
    @Mapping(target = "docs", source = "docs", qualifiedByName = "templateDocumentRefs")
    @Mapping(target = "documents", source = "docs", nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "suspendedAt", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    @Mapping(target = "audience", expression = "java(new java.util.ArrayList<>())")
    @Mapping(target = "serverUrls", expression = "java(new java.util.ArrayList<>())")
    EServiceTemplateVersion toDetailedTemplateVersion(EServiceTemplateVersionDetails source);

    Document toDocument(EServiceDoc source);

    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = "UNKNOWN")
    EServiceTemplateVersionState toDomainVersionState(it.pagopa.interop.generated.openapi.clients.bff.model.EServiceTemplateVersionState source);

    @Mapping(target = "id", source = "source.eserviceTemplate.id")
    @Mapping(target = "creatorId", source = "source.eserviceTemplate.creator.id")
    @Mapping(target = "name", source = "source.eserviceTemplate.name")
    @Mapping(target = "description", source = "source.eserviceTemplate.description")
    @Mapping(target = "intendedTarget", source = "source.eserviceTemplate.intendedTarget")
    @Mapping(target = "technology", source = "source.eserviceTemplate.technology")
    @Mapping(target = "mode", source = "source.eserviceTemplate.mode")
    @Mapping(target = "state", source = "source.eserviceTemplate", qualifiedByName = "resolveTemplateState")
    @Mapping(target = "personalData", source = "source.eserviceTemplate.personalData")
    @Mapping(target = "isSignalHubEnabled", source = "source.eserviceTemplate.isSignalHubEnabled")
    @Mapping(target = "asyncExchange", source = "source.eserviceTemplate.asyncExchange")
    @Mapping(target = "createdAt", source = "existing.createdAt")
    @Mapping(target = "updatedAt", source = "existing.updatedAt")
    @Mapping(target = "versions", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "riskAnalyses", expression = "java(resolveRiskAnalyses(source, existing))")
    @Mapping(target = "riskAnalysis", ignore = true)
    @Mapping(target = "instances", expression = "java(existing == null ? java.util.List.of() : existing.getInstances())")
    @Mapping(target = "instance", ignore = true)
    EServiceTemplate toTemplateFromVersionDetails(EServiceTemplateVersionDetails source, EServiceTemplate existing);

    @Named("resolveTemplateState")
    default EServiceTemplateState resolveTemplateState(EServiceTemplateDetails source) {
        if (source == null) {
            return EServiceTemplateState.UNKNOWN;
        }

        if (source.getDraftVersion() != null) {
            return EServiceTemplateState.DRAFT;
        }

        if (source.getVersions() == null || source.getVersions().isEmpty()) {
            return EServiceTemplateState.UNKNOWN;
        }

        boolean hasPublished = source.getVersions().stream()
                .anyMatch(version ->
                        version.getState()
                                == it.pagopa.interop.generated.openapi.clients.bff.model
                                .EServiceTemplateVersionState.PUBLISHED
                );

        // TODO Attualmente gli unici stati previsti sono DRAFT e PUBLISHED, ma vanno gestiti anche i rimanenti.

        return hasPublished
                ? EServiceTemplateState.PUBLISHED
                : EServiceTemplateState.UNKNOWN;
    }

    default EServiceTemplateInterface toInterface(EServiceDoc source, UUID templateId, UUID versionId) {
        return source == null
                ? null
                : new EServiceTemplateInterface(
                source.getId(),
                new EServiceTemplateRef(templateId),
                new EServiceTemplateVersionRef(versionId),
                source.getName(),
                source.getContentType(),
                source.getPrettyName(),
                source.getChecksum(),
                null
        );
    }

    default DocumentRef toDocumentRef(EServiceDoc source) {
        return source == null
                ? null
                : DocumentRef.builder()
                .id(source.getId())
                .build();
    }

    @Named("templateDocumentRefs")
    default List<DocumentRef> toDocumentRefs(List<EServiceDoc> source) {
        return source == null
                ? new ArrayList<>()
                : source.stream()
                .map(this::toDocumentRef)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    default List<EServiceRiskAnalysis> resolveRiskAnalyses(EServiceTemplateDetails source, EServiceTemplate existing) {
        var riskAnalyses = source == null ? null : source.getRiskAnalysis();

        if (riskAnalyses == null) {
            return existing != null && existing.getRiskAnalyses() != null
                    ? new ArrayList<>(existing.getRiskAnalyses())
                    : new ArrayList<>();
        }

        return toRiskAnalyses(riskAnalyses);
    }

    default List<EServiceRiskAnalysis> toRiskAnalyses(
            List<it.pagopa.interop.generated.openapi.clients.bff.model.EServiceTemplateRiskAnalysis> riskAnalyses
    ) {
        if (riskAnalyses == null) {
            return new ArrayList<>();
        }
        return riskAnalyses.stream()
                .map(riskAnalysis -> EServiceRiskAnalysis.builder()
                        .id(riskAnalysis.getId())
                        .name(riskAnalysis.getName())
                        .riskAnalysisForm(
                                riskAnalysis.getRiskAnalysisForm() == null
                                        ? null
                                        : RiskAnalysisForm.builder()
                                        .version(
                                                riskAnalysis.getRiskAnalysisForm()
                                                        .getVersion()
                                        )
                                        .answers(
                                                riskAnalysis.getRiskAnalysisForm()
                                                        .getAnswers()
                                        )
                                        .build()
                        )
                        .build()
                )
                .collect(Collectors.toCollection(ArrayList::new));
    }

    default List<EServiceRiskAnalysis> resolveRiskAnalyses(EServiceTemplateVersionDetails source, EServiceTemplate existing) {
        return resolveRiskAnalyses(source == null ? null : source.getEserviceTemplate(), existing);
    }
}
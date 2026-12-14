package it.pagopa.interop.common.eservice_template.application;

import it.pagopa.interop.common.eservice_template.application.command.*;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplate;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateUpdateFailureReason;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.interop.common.kernel.domain.EServiceTemplateRef;
import it.pagopa.interop.common.kernel.domain.TenantKind;
import org.springframework.plugin.core.Plugin;

public interface EServiceTemplateGateway extends Plugin<Channel> {
    EServiceTemplate createEServiceTemplate(EServiceTemplateCreationCommand command);

    EServiceTemplate getEServiceTemplate(EServiceTemplateRef templateRef);

    EServiceTemplate updateEServiceTemplate(EServiceTemplateRef templateRef, UpdateEServiceTemplateCommand command);

    EServiceTemplate updateEServiceTemplateMetadata(EServiceTemplateRef templateRef, UpdateEServiceTemplateCommand command);

    EServiceTemplate tryUpdateEServiceTemplateMetadata(EServiceTemplateRef templateRef, UpdateEServiceTemplateCommand command);

    void shouldFailToUpdateEServiceTemplateMetadata(EServiceTemplateUpdateFailureReason reason);

    EServiceTemplate updateTemplateName(EServiceTemplateRef templateRef, UpdateEServiceTemplateNameCommand command);

    EServiceTemplate updateTemplateIntendedTarget(EServiceTemplateRef templateRef, UpdateEServiceTemplateIntendedTargetCommand command);

    EServiceTemplate updateTemplateDescription(EServiceTemplateRef templateRef, UpdateEServiceTemplateDescriptionCommand command);

    EServiceTemplate createEServiceTemplateRiskAnalysis(EServiceTemplateRef templateRef, TenantKind targetKind, EServiceRiskAnalysis riskAnalysisForm);

    EServiceRiskAnalysis addRiskAnalysis(EServiceTemplateRef templateRef, CreateEServiceTemplateRiskAnalysisCommand command);

    void attemptTemplateNameUpdate(EServiceTemplateRef templateRef, UpdateEServiceTemplateNameCommand command);

    void attemptTemplateDescriptionUpdate(EServiceTemplateRef templateRef, UpdateEServiceTemplateDescriptionCommand command);

    void attemptTemplateIntendedTargetUpdate(EServiceTemplateRef templateRef, UpdateEServiceTemplateIntendedTargetCommand command);

    void attemptTemplateCreation(EServiceTemplateCreationCommand command);

    void attemptAddRiskAnalysis(EServiceTemplateRef templateRef, CreateEServiceTemplateRiskAnalysisCommand command);
}

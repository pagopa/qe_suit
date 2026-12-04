package it.pagopa.interop.common.journey.infrastructure;

import it.pagopa.infrastructure.context.InMemoryEntityStore;
import it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateRequestFactory;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.EServiceRequestFactory;
import it.pagopa.interop.common.eservice.application.EServiceRiskAnalysisUseCase;
import it.pagopa.interop.common.eservice.domain.EServiceMode;
import it.pagopa.interop.common.eservice.domain.EServiceTechnology;
import it.pagopa.interop.common.eservice_template.application.*;
import it.pagopa.interop.common.eservice_template.application.command.PrepareEServiceTemplateForPublishingCommand;
import it.pagopa.interop.common.eservice_template.domain.*;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.interop.common.kernel.domain.Tenant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersionState.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EServiceTemplateJourneyTest {
    private final EServiceTemplateUseCase templates = mock(EServiceTemplateUseCase.class);
    private final EServiceTemplateVersionGateway gateway = mock(EServiceTemplateVersionGateway.class);
    private final BffEServiceTemplateRequestFactory factory = new BffEServiceTemplateRequestFactory();
    private final EServiceRiskAnalysisUseCase riskAnalysisUseCase = mock(EServiceRiskAnalysisUseCase.class);
    private final AuthSession currentUserSession = mock(AuthSession.class);
    private final EServiceTemplateVersionUseCase versions = new EServiceTemplateVersionUseCase(
            gateway, factory, templates, riskAnalysisUseCase, currentUserSession);
    private final InMemoryEntityStore store = new InMemoryEntityStore();
    private final AuthSession authSession = mock(AuthSession.class);
    private final EServiceTemplateJourneyImpl journey = new EServiceTemplateJourneyImpl(
            templates, versions, mock(EServiceTemplateInstanceUseCase.class),
            mock(EServiceDescriptorUseCase.class), factory, mock(EServiceRequestFactory.class), store, authSession);
    private final EServiceTemplateVersion draft = EServiceTemplateVersion.builder()
            .id(UUID.randomUUID()).version("1").state(DRAFT).build();
    private final EServiceTemplate template = EServiceTemplate.builder().id(UUID.randomUUID())
            .technology(EServiceTechnology.SOAP).version(draft).build();

    @ParameterizedTest
    @ValueSource(strings = {"soap12-un-indirizzo.wsdl", "soap11-indirizzo-commentato-dopo.wsdl",
            "openapi3-riferimenti.yaml", "openapi3-riferimenti.json"})
    void explicitFixtureIsUploadedBeforePublishingAndSnapshotDownload(String fixture) {
        var command = factory.defaultCreationEServiceTemplateCommand()
                .interfaceDocumentPath("assets/eservice-template/" + fixture);
        when(templates.createEServiceTemplate(command)).thenReturn(template);
        var uploaded = draft.toBuilder().interfaceDocument(new EServiceTemplateInterface(
                UUID.randomUUID(), template.getRef(), draft.getRef(), fixture, "application/xml", null)).build();
        var published = uploaded.toBuilder().state(PUBLISHED).build();
        when(gateway.getEServiceTemplateVersion(template.getRef(), draft.getRef())).thenReturn(uploaded);
        when(gateway.publishEServiceTemplateVersion(template.getRef(), draft.getRef())).thenReturn(published);

        journey.createEServiceTemplate(command, PUBLISHED);

        var order = inOrder(gateway);
        order.verify(gateway).uploadInterface(template.getRef(), draft.getRef(), "assets/eservice-template/" + fixture);
        order.verify(gateway).getEServiceTemplateVersion(template.getRef(), draft.getRef());
        order.verify(gateway).publishEServiceTemplateVersion(template.getRef(), draft.getRef());
        order.verify(gateway).downloadInterface(template.getRef(), draft.getRef());
        verifyNoMoreInteractions(gateway);
    }

    @Test
    void draftCreationDoesNotUploadOrPublish() {
        var command = factory.defaultCreationEServiceTemplateCommand();
        var gatewaySnapshot = template.toBuilder().name("gateway snapshot").build();
        store.upsert(gatewaySnapshot);
        when(templates.createEServiceTemplate(command)).thenReturn(template);

        journey.createEServiceTemplate(command, DRAFT);

        assertThat(store.getLastOrThrow(EServiceTemplate.class)).isSameAs(gatewaySnapshot);
        verifyNoInteractions(gateway);
    }

    @Test
    void defaultsSelectExistingSoapFixtureAndDoNotOverwriteAlreadyUploadedInterface() {
        when(gateway.getEServiceTemplateVersion(template.getRef(), draft.getRef())).thenReturn(draft);
        versions.prepareVersionForPublishing(new PrepareEServiceTemplateForPublishingCommand(template, draft));
        verify(gateway).uploadInterface(template.getRef(), draft.getRef(),
                "assets/eservice-template/soap11-due-indirizzi.wsdl");
        clearInvocations(gateway);
        var uploaded = draft.toBuilder().interfaceDocument(new EServiceTemplateInterface(
                UUID.randomUUID(), template.getRef(), draft.getRef(), "original", "application/xml", new byte[]{1})).build();
        when(gateway.getEServiceTemplateVersion(template.getRef(), uploaded.getRef())).thenReturn(uploaded);
        assertThat(versions.prepareVersionForPublishing(
                new PrepareEServiceTemplateForPublishingCommand(template, uploaded, "another-fixture")))
                .isSameAs(uploaded);
        verify(gateway).getEServiceTemplateVersion(template.getRef(), uploaded.getRef());
        verifyNoMoreInteractions(gateway);
    }

    @Test
    void refreshUpsertsPreserveTemplateAlias() {
        store.upsert("TPL-1", template);
        var refreshed = template.toBuilder().name("refreshed").build();
        store.upsert(refreshed);
        assertThat(store.getByAliasOrThrow("TPL-1", EServiceTemplate.class)).isSameAs(refreshed);
    }

    @Test
    void receiveModeUploadsRiskAnalysisUsingSessionDefaultsOrCommandOverrides() {
        var uploaded = draft.toBuilder().interfaceDocument(new EServiceTemplateInterface(
                UUID.randomUUID(), template.getRef(), draft.getRef(), "original", "application/xml", new byte[]{1})).build();
        var receiveTemplate = template.toBuilder().mode(EServiceMode.RECEIVE).version(uploaded).build();
        var defaultRiskAnalysis = EServiceRiskAnalysis.builder().id(UUID.randomUUID()).name("default-ra").build();
        when(currentUserSession.getTenant()).thenReturn(Tenant.COMUNE_DI_MILANO);
        when(riskAnalysisUseCase.buildRiskAnalysis(Tenant.COMUNE_DI_MILANO, true)).thenReturn(defaultRiskAnalysis);
        when(gateway.getEServiceTemplateVersion(receiveTemplate.getRef(), uploaded.getRef())).thenReturn(uploaded);

        versions.prepareVersionForPublishing(
                new PrepareEServiceTemplateForPublishingCommand(receiveTemplate, uploaded));

        verify(templates).uploadRiskAnalysis(receiveTemplate, Tenant.COMUNE_DI_MILANO.getTenantType(), defaultRiskAnalysis);

        clearInvocations(templates, riskAnalysisUseCase, currentUserSession);
        var customRiskAnalysis = EServiceRiskAnalysis.builder().id(UUID.randomUUID()).name("custom-ra").build();

        versions.prepareVersionForPublishing(new PrepareEServiceTemplateForPublishingCommand(
                receiveTemplate, uploaded, null, Tenant.SOGECAP, customRiskAnalysis));

        verify(templates).uploadRiskAnalysis(receiveTemplate, Tenant.SOGECAP.getTenantType(), customRiskAnalysis);
        verifyNoInteractions(currentUserSession, riskAnalysisUseCase);
    }
}

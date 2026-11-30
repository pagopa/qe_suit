package it.pagopa.interop.common.purpose.infrastructure.cucumber;

import io.cucumber.datatable.DataTable;
import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.application.EServiceRiskAnalysisUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceMode;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceRiskAnalysis;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose.application.PurposeUseCase;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.common.purpose.domain.PurposeVersion;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import it.pagopa.interop.common.purpose.domain.RiskAnalysisSigningState;
import it.pagopa.interop.common.purpose.infrastructure.cucumber.dto.PurposeAliasConfiguration;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.m2m.kernel.domain.M2MRole;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PurposeStepsTest {
    private final EntityStore entities = mock(EntityStore.class);
    private final InteropJourney interopJourney = mock(InteropJourney.class);
    private final PurposeUseCase useCase = mock(PurposeUseCase.class);
    private final AuthSession userSession = mock(AuthSession.class);
    private final CurrentChannel<Channel> currentChannel = mock(CurrentChannel.class);
    private final EServiceRiskAnalysisUseCase riskAnalysisUseCase = mock(EServiceRiskAnalysisUseCase.class);
    private final PurposeSteps steps = new PurposeSteps(entities, interopJourney, useCase, riskAnalysisUseCase, userSession);
    private final PurposeVersion waiting = PurposeVersion.builder()
            .id(UUID.randomUUID()).createdAt(Instant.EPOCH)
            .purposeVersionState(PurposeVersionState.WAITING_FOR_APPROVAL).build();
    private final Purpose purpose = Purpose.builder().id(UUID.randomUUID()).version(waiting).build();

    @ParameterizedTest
    @CsvSource({
            "COMUNE_DI_COMUN_NUOVO, ACTIVE",
            "COMUNE_DI_MILANO, ACTIVE",
            "COMUNE_DI_COMUN_NUOVO, DRAFT",
            "COMUNE_DI_MILANO, DRAFT"
    })
    void createsPurposeFromLastPublishedTemplateAndLastEService(Tenant consumer, PurposeVersionState state) {
        PurposeTemplate firstPublished = PurposeTemplate.builder().id(UUID.randomUUID())
                .state(PurposeTemplateState.PUBLISHED).build();
        PurposeTemplate lastPublished = PurposeTemplate.builder().id(UUID.randomUUID())
                .state(PurposeTemplateState.PUBLISHED).build();
        PurposeTemplate draft = PurposeTemplate.builder().id(UUID.randomUUID())
                .state(PurposeTemplateState.DRAFT).build();
        EService eService = EService.builder().id(UUID.randomUUID()).build();
        when(entities.getAll(PurposeTemplate.class)).thenReturn(List.of(firstPublished, lastPublished, draft));
        when(entities.getLastOrThrow(EService.class)).thenReturn(eService);
        when(interopJourney.withConsumer(consumer)).thenReturn(interopJourney);

        if (state == PurposeVersionState.DRAFT) {
            steps.createDraftPurposeFromTemplate(consumer);
        } else {
            steps.createPublishedPurposeFromTemplate(consumer);
        }

        var order = inOrder(interopJourney);
        order.verify(interopJourney).withConsumer(consumer);
        order.verify(interopJourney).createPurposeFromTemplateAndLinkToEService(
                lastPublished, eService, state);
        verifyNoMoreInteractions(interopJourney);
        verifyNoInteractions(useCase, userSession, currentChannel);
    }

    @Test
    void verifiesMalformedMetadataUpdateThroughTheUseCase() {
        steps.shouldFailToUpdatePurposeMetadataAsMalformed();

        verify(useCase).shouldFailToUpdatePurposeMetadataAsMalformed();
        verifyNoMoreInteractions(useCase);
        verifyNoInteractions(entities, interopJourney, userSession, currentChannel);
    }

    @Test
    void verifiesConflictingMetadataUpdateThroughTheUseCase() {
        steps.shouldFailToUpdatePurposeMetadataAsConflict();

        verify(useCase).shouldFailToUpdatePurposeMetadataAsConflict();
        verifyNoMoreInteractions(useCase);
        verifyNoInteractions(entities, interopJourney, userSession, currentChannel);
    }

    @Test
    void failsBeforeCreatingDraftPurposeWhenNoPublishedTemplateExists() {
        when(entities.getAll(PurposeTemplate.class)).thenReturn(List.of(
                PurposeTemplate.builder().id(UUID.randomUUID()).state(PurposeTemplateState.DRAFT).build()));

        assertThatThrownBy(() -> steps.createDraftPurposeFromTemplate(Tenant.COMUNE_DI_COMUN_NUOVO))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("template finalita pubblicato");

        verifyNoInteractions(interopJourney, useCase, userSession, currentChannel);
    }

    @Test
    void failsBeforeCreatingPurposeWhenNoTemplateExists() {
        when(entities.getAll(PurposeTemplate.class)).thenReturn(List.of());

        assertThatThrownBy(() -> steps.createPublishedPurposeFromTemplate(Tenant.COMUNE_DI_COMUN_NUOVO))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("template finalita pubblicato");

        verifyNoInteractions(interopJourney, useCase, userSession, currentChannel);
    }

    @ParameterizedTest
    @EnumSource(value = PurposeTemplateState.class, mode = EnumSource.Mode.EXCLUDE, names = "PUBLISHED")
    void failsBeforeCreatingPurposeWhenNoPublishedTemplateExists(PurposeTemplateState state) {
        when(entities.getAll(PurposeTemplate.class)).thenReturn(List.of(
                PurposeTemplate.builder().id(UUID.randomUUID()).state(state).build()));

        assertThatThrownBy(() -> steps.createPublishedPurposeFromTemplate(Tenant.COMUNE_DI_COMUN_NUOVO))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("template finalita pubblicato");

        verifyNoInteractions(interopJourney, useCase, userSession, currentChannel);
    }

    @Test
    void failsBeforeCreatingPurposeWhenEServiceIsMissing() {
        when(entities.getAll(PurposeTemplate.class)).thenReturn(List.of(
                PurposeTemplate.builder().id(UUID.randomUUID()).state(PurposeTemplateState.PUBLISHED).build()));
        when(entities.getLastOrThrow(EService.class))
                .thenThrow(new NoSuchElementException("EService not found"));

        assertThatThrownBy(() -> steps.createPublishedPurposeFromTemplate(Tenant.COMUNE_DI_COMUN_NUOVO))
                .isInstanceOf(NoSuchElementException.class).hasMessage("EService not found");

        verifyNoInteractions(interopJourney, useCase, userSession, currentChannel);
    }

    @ParameterizedTest
    @EnumSource(PurposeVersionState.class)
    void createsReversePurposeAsTheRequestedConsumer(PurposeVersionState state) {
        EService eService = EService.builder().id(UUID.randomUUID()).build();
        EServiceRiskAnalysis riskAnalysis = EServiceRiskAnalysis.builder().id(UUID.randomUUID()).build();
        when(entities.getLastOrThrow(EService.class)).thenReturn(eService);
        when(entities.getLastOrThrow(EServiceRiskAnalysis.class)).thenReturn(riskAnalysis);
        when(interopJourney.withConsumer(Tenant.COMUNE_DI_COMUN_NUOVO, UserRole.ADMIN))
                .thenReturn(interopJourney);

        steps.createReversePurposeForEService(state, Tenant.COMUNE_DI_COMUN_NUOVO);

        var order = inOrder(interopJourney);
        order.verify(interopJourney).withConsumer(Tenant.COMUNE_DI_COMUN_NUOVO, UserRole.ADMIN);
        order.verify(interopJourney).createReversePurposeAndLinkToEService(eService, riskAnalysis, state);
        verifyNoMoreInteractions(interopJourney);
        verifyNoInteractions(useCase, userSession, currentChannel);
    }

    @Test
    void failsBeforeCreatingReversePurposeWhenRiskAnalysisIsMissing() {
        EService eService = EService.builder().id(UUID.randomUUID()).build();
        when(entities.getLastOrThrow(EService.class)).thenReturn(eService);
        when(entities.getLastOrThrow(EServiceRiskAnalysis.class))
                .thenThrow(new IllegalStateException("Risk analysis not found"));

        assertThatThrownBy(() -> steps.createReversePurposeForEService(
                PurposeVersionState.ACTIVE, Tenant.COMUNE_DI_COMUN_NUOVO))
                .isInstanceOf(IllegalStateException.class).hasMessage("Risk analysis not found");

        verifyNoInteractions(interopJourney, useCase, userSession, currentChannel);
    }

    @ParameterizedTest
    @EnumSource(value = Channel.class, names = {"BFF", "M2M_V3"})
    void updatesDailyCallsAsThePurposeConsumerUsingItsOwnEService(Channel channel) {
        when(currentChannel.getCurrentChannel()).thenReturn(channel);
        var eService = EService.builder().id(UUID.randomUUID()).build();
        var activePurpose = result(PurposeVersionState.ACTIVE).toBuilder()
                .eserviceId(eService.getId()).consumerId(Tenant.COMUNE_DI_COMUN_NUOVO.getOrganizationId()).build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(activePurpose);
        when(entities.getById(eService.getId(), EService.class)).thenReturn(Optional.of(eService));

        steps.updatePurposeDailyCallsEstimateBeyondThreshold();

        verifySession(Tenant.COMUNE_DI_COMUN_NUOVO);
        verifyNoInteractions(currentChannel);
        verify(useCase).updatePurposeDailyCallsEstimateBeyondThreshold(activePurpose, eService);
    }

    @Test
    void failsBeforeUpdatingWhenThePurposeEServiceIsMissing() {
        var activePurpose = result(PurposeVersionState.ACTIVE).toBuilder().eserviceId(UUID.randomUUID()).build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(activePurpose);

        assertThatThrownBy(steps::updatePurposeDailyCallsEstimateBeyondThreshold)
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("E-service not found");
        verifyNoInteractions(useCase, userSession, currentChannel);
    }

    @ParameterizedTest
    @EnumSource(value = EServiceMode.class, names = {"DELIVER", "RECEIVE"})
    void updatesMetadataThroughTheGatewayForTheEServiceMode(EServiceMode mode) {
        var eService = EService.builder().id(UUID.randomUUID()).mode(mode).build();
        var purpose = Purpose.builder().id(UUID.randomUUID()).eserviceId(eService.getId())
                .title("Titolo iniziale").description("Descrizione iniziale").build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);
        when(entities.getById(eService.getId(), EService.class)).thenReturn(Optional.of(eService));
        DataTable dataTable = DataTable.create(List.of(
                List.of("campo", "valore"),
                List.of("title", "Nuovo titolo"),
                List.of("description", "Nuova descrizione"),
                List.of("isFreeOfCharge", "false"),
                List.of("freeOfChargeReason", "Esenzione richiesta"),
                List.of("dailyCalls", "123")
        ));

        steps.updatePurposeMetadata(UserRole.ADMIN, Tenant.COMUNE_DI_COMUN_NUOVO, dataTable);

        if (mode == EServiceMode.RECEIVE) {
            verify(useCase).updateReversePurposeMetadata(
                    purpose, "Nuovo titolo", "Nuova descrizione", false, "Esenzione richiesta", 123);
        } else {
            verify(useCase).updatePurposeMetadata(
                    purpose, "Nuovo titolo", "Nuova descrizione", false, "Esenzione richiesta", 123);
        }
        verifyNoMoreInteractions(useCase);
    }

    @ParameterizedTest
    @CsvSource({"DELIVER, ADMIN", "RECEIVE, ADMIN", "DELIVER, API", "RECEIVE, API"})
    void attemptsMetadataUpdateWithoutCallingTheSuccessOperation(EServiceMode mode, UserRole role) {
        var eService = EService.builder().id(UUID.randomUUID()).mode(mode).build();
        var purpose = Purpose.builder().id(UUID.randomUUID()).eserviceId(eService.getId())
                .title("Titolo iniziale").description("Descrizione iniziale").build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);
        when(entities.getById(eService.getId(), EService.class)).thenReturn(Optional.of(eService));

        steps.tryToUpdatePurposeMetadata(role, Tenant.COMUNE_DI_COMUN_NUOVO, DataTable.create(List.of(
                List.of("campo", "valore"), List.of("title", "Nuovo titolo"))));

        var order = inOrder(interopJourney, useCase);
        if (role == UserRole.ADMIN) {
            order.verify(interopJourney).withConsumer(Tenant.COMUNE_DI_COMUN_NUOVO);
        } else {
            order.verify(interopJourney).withConsumer(Tenant.COMUNE_DI_COMUN_NUOVO, role);
        }
        if (mode == EServiceMode.RECEIVE) {
            order.verify(useCase).tryToUpdateReversePurposeMetadata(
                    purpose, "Nuovo titolo", "Descrizione iniziale", null, null, null);
        } else {
            order.verify(useCase).tryToUpdatePurposeMetadata(
                    purpose, "Nuovo titolo", "Descrizione iniziale", null, null, null);
        }
        verifyNoMoreInteractions(interopJourney, useCase);
    }

    @Test
    void rejectsInvalidOptionalMetadataValuesBeforeCallingTheUseCase() {
        var eService = EService.builder().id(UUID.randomUUID()).mode(EServiceMode.DELIVER).build();
        var purpose = Purpose.builder().id(UUID.randomUUID()).eserviceId(eService.getId()).build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);
        when(entities.getById(eService.getId(), EService.class)).thenReturn(Optional.of(eService));

        assertThatThrownBy(() -> steps.updatePurposeMetadata(
                UserRole.ADMIN, Tenant.COMUNE_DI_COMUN_NUOVO, DataTable.create(List.of(
                        List.of("campo", "valore"), List.of("isFreeOfCharge", "yes")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Valore booleano non valido");

        assertThatThrownBy(() -> steps.updatePurposeMetadata(
                UserRole.ADMIN, Tenant.COMUNE_DI_COMUN_NUOVO, DataTable.create(List.of(
                        List.of("campo", "valore"), List.of("dailyCalls", "many")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Valore intero non valido");

        verifyNoInteractions(interopJourney, useCase);
    }

    @ParameterizedTest
    @EnumSource(value = Channel.class, names = {"BFF", "M2M_V3"})
    void approvesWaitingVersionAsRequestedTenant(Channel channel) {
        when(currentChannel.getCurrentChannel()).thenReturn(channel);
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);
        when(useCase.activatePurpose(purpose, waiting, null)).thenReturn(result(PurposeVersionState.ACTIVE));

        steps.approvePurpose(Tenant.COMUNE_DI_MILANO, PurposeVersionState.ACTIVE);

        verifySession(Tenant.COMUNE_DI_MILANO);
        verifyNoInteractions(currentChannel);
        verify(useCase).activatePurpose(purpose, waiting, null);
    }

    @ParameterizedTest
    @EnumSource(value = Channel.class, names = {"BFF", "M2M_V3"})
    void rejectsWaitingVersionWithAgreedReason(Channel channel) {
        when(currentChannel.getCurrentChannel()).thenReturn(channel);
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);
        when(useCase.rejectPurpose(purpose, waiting, "Rifiutata nell'ambito del test"))
                .thenReturn(result(PurposeVersionState.REJECTED));

        steps.rejectPurpose(Tenant.COMUNE_DI_MILANO, PurposeVersionState.REJECTED);

        verifySession(Tenant.COMUNE_DI_MILANO);
        verifyNoInteractions(currentChannel);
        verify(useCase).rejectPurpose(purpose, waiting, "Rifiutata nell'ambito del test");
    }

    @ParameterizedTest
    @EnumSource(value = Channel.class, names = {"BFF", "M2M_V3"})
    void failsBeforeOperationWhenNoWaitingVersionExists(Channel channel) {
        when(currentChannel.getCurrentChannel()).thenReturn(channel);
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(result(PurposeVersionState.ACTIVE));

        assertThatThrownBy(() -> steps.rejectPurpose(Tenant.COMUNE_DI_MILANO, PurposeVersionState.REJECTED))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("waiting for approval");
        verifyNoInteractions(useCase);
    }

    @ParameterizedTest
    @EnumSource(value = Channel.class, names = {"BFF", "M2M_V3"})
    void checksRequestedStateOfTheProcessedVersion(Channel channel) {
        when(currentChannel.getCurrentChannel()).thenReturn(channel);
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);
        when(useCase.rejectPurpose(purpose, waiting, "Rifiutata nell'ambito del test"))
                .thenReturn(result(PurposeVersionState.ACTIVE));

        assertThatThrownBy(() -> steps.rejectPurpose(Tenant.COMUNE_DI_MILANO, PurposeVersionState.REJECTED))
                .isInstanceOf(AssertionError.class);
    }

    private void verifySession(Tenant tenant) {
        verify(userSession).set(tenant);
        verifyNoMoreInteractions(userSession);
    }

    private Purpose result(PurposeVersionState state) {
        return purpose.toBuilder().clearVersions()
                .version(waiting.toBuilder().purposeVersionState(state).build()).build();
    }

    @Test
    void createsDraftPurposesForDeliverEServiceAndRegistersAliases() {
        var eService = EService.builder().id(UUID.randomUUID()).mode(EServiceMode.DELIVER).build();
        when(entities.getByAliasOrThrow("ES-1", EService.class)).thenReturn(eService);
        when(entities.getByAlias(anyString(), eq(Purpose.class))).thenReturn(Optional.empty());
        when(interopJourney.withConsumer(Tenant.PAGO_PA, UserRole.ADMIN)).thenReturn(interopJourney);

        steps.draftPurposesCreatedForEServiceWithDistinctNames(
                Tenant.PAGO_PA,
                "ES-1",
                List.of(aliasConfig("F-1"), aliasConfig("F-2"))
        );

        verify(interopJourney, times(2)).withConsumer(Tenant.PAGO_PA, UserRole.ADMIN);
        verify(interopJourney).createPurposeAndLinkToEService(eService, PurposeVersionState.DRAFT, "F-1");
        verify(interopJourney).createPurposeAndLinkToEService(eService, PurposeVersionState.DRAFT, "F-2");
    }

    @Test
    void createsDraftReversePurposesForReceiveEServiceUsingProducerRiskAnalysis() {
        var eService = EService.builder().id(UUID.randomUUID()).mode(EServiceMode.RECEIVE).build();
        var riskAnalysis = EServiceRiskAnalysis.builder().id(UUID.randomUUID()).build();
        when(entities.getByAliasOrThrow("ES-1", EService.class)).thenReturn(eService);
        when(entities.getByAlias("F-1", Purpose.class)).thenReturn(Optional.empty());
        when(entities.getLast(EServiceRiskAnalysis.class)).thenReturn(Optional.empty());
        when(riskAnalysisUseCase.getRiskAnalysis(eService)).thenReturn(riskAnalysis);
        when(interopJourney.withConsumer(Tenant.PAGO_PA, UserRole.ADMIN)).thenReturn(interopJourney);

        steps.draftPurposesCreatedForEServiceWithDistinctNames(
                Tenant.PAGO_PA,
                "ES-1",
                List.of(aliasConfig("F-1"))
        );

        verify(interopJourney).withConsumer(Tenant.PAGO_PA, UserRole.ADMIN);
        verify(interopJourney).createReversePurposeAndLinkToEService(
                eService,
                riskAnalysis,
                PurposeVersionState.DRAFT,
                "F-1"
        );
    }

    @Test
    void clonesSourcePurposeForSameEService() {
        var eService = EService.builder().id(UUID.randomUUID()).build();
        when(entities.getByAliasOrThrow("ES-1", EService.class)).thenReturn(eService);
        when(entities.getByAliasOrThrow("F-1", Purpose.class)).thenReturn(purpose);
        when(interopJourney.withConsumer(Tenant.PAGO_PA, UserRole.ADMIN)).thenReturn(interopJourney);

        steps.anotherPurposeWithDuplicatedName(Tenant.PAGO_PA, "ES-1", "F-1");

        verify(interopJourney).withConsumer(Tenant.PAGO_PA, UserRole.ADMIN);
        verify(interopJourney).clonePurpose(purpose, eService);
    }

    @Test
    void createsDraftPurposeFromTemplateAndRegistersAlias() {
        var eService = EService.builder().id(UUID.randomUUID()).build();
        var template = PurposeTemplate.builder().id(UUID.randomUUID()).build();
        when(entities.getByAlias("F-2", Purpose.class)).thenReturn(Optional.empty());
        when(entities.getByAliasOrThrow("ES-1", EService.class)).thenReturn(eService);
        when(entities.getLastOrThrow(PurposeTemplate.class)).thenReturn(template);
        when(interopJourney.withConsumer(Tenant.PAGO_PA, UserRole.ADMIN)).thenReturn(interopJourney);

        steps.draftPurposeCreatedFromTemplateForEService(Tenant.PAGO_PA, "ES-1", "F-2");

        verify(interopJourney).withConsumer(Tenant.PAGO_PA, UserRole.ADMIN);
        verify(interopJourney).createPurposeFromTemplateAndLinkToEService(
                template,
                eService,
                PurposeVersionState.DRAFT,
                "F-2"
        );
    }

    @Test
    void setsUpPurposeAndBringsRiskAnalysisToRequestedSigningStateForReviewer() {
        when(interopJourney.withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)).thenReturn(interopJourney);
        when(interopJourney.createEService(EServiceDescriptorState.PUBLISHED)).thenReturn(interopJourney);
        when(interopJourney.withConsumer(Tenant.PAGO_PA, UserRole.ADMIN)).thenReturn(interopJourney);
        when(interopJourney.linkAgreement(AgreementState.ACTIVE)).thenReturn(interopJourney);
        when(interopJourney.createPurpose(PurposeVersionState.DRAFT)).thenReturn(interopJourney);
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);

        steps.purposeRiskAnalysisInStateAssignedToReviewer("approvata", Tenant.PAGO_PA);

        verify(interopJourney).bringPurposeRiskAnalysisToStateForReviewer(
                purpose,
                Tenant.PAGO_PA,
                RiskAnalysisSigningState.SIGNED
        );
    }

    private static PurposeAliasConfiguration aliasConfig(String alias) {
        var config = new PurposeAliasConfiguration();
        config.setAlias(alias);
        return config;
    }

    @Test
    void delegatesCloningOfTheSelectedPurposeWithoutChangingSessionOrChannel() {
        steps.attemptPurposeCloning(purpose);

        verify(useCase).attemptPurposeCloning(purpose);
        verifyNoMoreInteractions(useCase);
        verifyNoInteractions(entities, interopJourney, userSession, currentChannel);
    }

    @Test
    void attemptsCreateReversePurposeWithExistingPurposeNameForReceiveEService() {
        var eService = EService.builder().id(UUID.randomUUID()).mode(EServiceMode.RECEIVE).build();
        var existingPurpose = purpose.toBuilder().eserviceId(eService.getId()).title("Finalità Esistente").build();
        var riskAnalysis = EServiceRiskAnalysis.builder().id(UUID.randomUUID()).build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(existingPurpose);
        when(entities.getById(eService.getId(), EService.class)).thenReturn(Optional.of(eService));
        when(entities.getLast(EServiceRiskAnalysis.class)).thenReturn(Optional.of(riskAnalysis));

        steps.attemptCreatePurposeWithExistingPurposeName();

        verify(useCase).attemptCreateReversePurposeWithTitle(eService, riskAnalysis, "Finalità Esistente");
    }

    @Test
    void attemptsCreatePurposeFromTemplateWithExistingPurposeName() {
        var eService = EService.builder().id(UUID.randomUUID()).build();
        var template = PurposeTemplate.builder().id(UUID.randomUUID()).build();
        var existingPurpose = purpose.toBuilder().eserviceId(eService.getId()).title("Finalità Esistente").build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(existingPurpose);
        when(entities.getLastOrThrow(PurposeTemplate.class)).thenReturn(template);
        when(entities.getById(eService.getId(), EService.class)).thenReturn(Optional.of(eService));

        steps.attemptCreatePurposeFromTemplateWithExistingPurposeName();

        verify(useCase).attemptCreatePurposeFromTemplateWithTitle(template, eService, "Finalità Esistente");
    }

    @Test
    void attemptsUpdatePurposeFromTemplateWithExistingPurposeName() {
        var template = PurposeTemplate.builder().id(UUID.randomUUID()).build();
        var targetPurpose = purpose.toBuilder().id(UUID.randomUUID()).title("F-2").build();
        var sourcePurpose = purpose.toBuilder().id(UUID.randomUUID()).title("F-1").build();
        when(entities.getByAliasOrThrow("F-2", Purpose.class)).thenReturn(targetPurpose);
        when(entities.getByAliasOrThrow("F-1", Purpose.class)).thenReturn(sourcePurpose);
        when(entities.getLastOrThrow(PurposeTemplate.class)).thenReturn(template);

        steps.attemptUpdatePurposeFromTemplateWithExistingPurposeName("F-2", "F-1");

        verify(useCase).attemptNameUpdateFromTemplate(template, targetPurpose, "F-1");
    }

    @Test
    void attemptsSaveValidAnswersInPurposeRiskAnalysis() {
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);

        steps.attemptSaveValidAnswersInPurposeRiskAnalysis();

        verify(useCase).attemptRiskAnalysisFormUpdate(purpose);
    }

    @ParameterizedTest
    @EnumSource(value = EServiceMode.class, names = {"DELIVER", "RECEIVE"})
    void attemptsPartialNameUpdateWithAnotherPurposeNameUsingTheModeSpecificPatchOperation(EServiceMode mode) {
        var eService = EService.builder().id(UUID.randomUUID()).mode(mode).build();
        var targetPurpose = purpose.toBuilder()
                .id(UUID.randomUUID())
                .eserviceId(eService.getId())
                .title("Titolo F-2")
                .description("Descrizione F-2")
                .build();
        var existingPurpose = purpose.toBuilder()
                .id(UUID.randomUUID())
                .eserviceId(eService.getId())
                .title("Titolo F-1")
                .build();
        when(entities.getById(eService.getId(), EService.class)).thenReturn(Optional.of(eService));

        steps.attemptPartialNameUpdateWithAnotherPurposeName(targetPurpose, existingPurpose);

        if (mode == EServiceMode.RECEIVE) {
            verify(useCase).tryToUpdateReversePurposeMetadata(
                    targetPurpose, "Titolo F-1", "Descrizione F-2", null, null, null);
        } else {
            verify(useCase).tryToUpdatePurposeMetadata(
                    targetPurpose, "Titolo F-1", "Descrizione F-2", null, null, null);
        }
        verifyNoMoreInteractions(useCase);
        verifyNoInteractions(interopJourney, userSession, currentChannel);
    }

    @Test
    void signsRiskAnalysisWithStaleMetadataVersionReadBeforeConcurrentUpdate() {
        User reviewer = User.getTenantUser(Tenant.PAGO_PA, UserRole.REVIEWER);
        Purpose initial = purpose.toBuilder()
                .id(UUID.randomUUID())
                .consumerId(Tenant.PAGO_PA.getOrganizationId())
                .title("Finalita")
                .description("Descrizione iniziale")
                .metadataVersion(3)
                .build();
        Purpose afterUpdate = initial.toBuilder()
                .description("Descrizione iniziale aggiornata")
                .metadataVersion(4)
                .build();
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(initial, initial, afterUpdate);
        when(useCase.getPurpose(initial)).thenReturn(initial);
        when(userSession.getActor()).thenReturn(reviewer);
        when(userSession.getTenant()).thenReturn(Tenant.PAGO_PA);
        when(useCase.updatePurposeMetadata(
                initial, "Finalita", "Descrizione iniziale aggiornata", null, null, null
        )).thenReturn(afterUpdate);

        steps.reviewerReadsRiskAnalysisData();
        steps.riskAnalysisUpdatedAfterReviewerRead();
        steps.attemptRiskAnalysisSigningWithStaleMetadataVersion();

        var order = inOrder(userSession, useCase);
        order.verify(useCase).getPurpose(initial);
        order.verify(userSession).set(User.getTenantAdmin(Tenant.PAGO_PA), Tenant.PAGO_PA);
        order.verify(useCase).updatePurposeMetadata(
                initial, "Finalita", "Descrizione iniziale aggiornata", null, null, null);
        order.verify(userSession).set(reviewer, Tenant.PAGO_PA);
        order.verify(useCase).attemptRiskAnalysisSigning(afterUpdate, 3);
    }

    @Test
    void delegatesTheFreeTextAnswerUpdateWithoutChangingTheActorOrChannel() {
        steps.attemptUpdateWithRiskAnalysisFreeTextAnswer(purpose, "Reason https://example.org");

        verify(useCase).attemptUpdateWithRiskAnalysisFreeTextAnswer(purpose, "Reason https://example.org");
        verifyNoMoreInteractions(useCase);
        verifyNoInteractions(entities, interopJourney, userSession, currentChannel, riskAnalysisUseCase);
    }

    @Test
    void bindsTheError210ActionUsingTheExistingPurposeParameterType() throws Exception {
        var parameters = new it.pagopa.interop.common.infrastructure.cucumber.parameter_type.ScenarioParameterTypes(entities);
        var registry = new io.cucumber.cucumberexpressions.ParameterTypeRegistry(java.util.Locale.ITALIAN);
        String regex = parameters.getClass().getMethod("currentPurpose", String.class)
                .getAnnotation(io.cucumber.java.ParameterType.class).value();
        registry.defineParameterType(new io.cucumber.cucumberexpressions.ParameterType<>(
                "currentPurpose", regex, Purpose.class, parameters::currentPurpose));
        var annotation = PurposeSteps.class
                .getMethod("attemptUpdateWithRiskAnalysisFreeTextAnswer", Purpose.class, String.class)
                .getAnnotation(io.cucumber.java.en.When.class);
        when(entities.getLastOrThrow(Purpose.class)).thenReturn(purpose);
        var arguments = new io.cucumber.cucumberexpressions.ExpressionFactory(registry)
                .createExpression(annotation.value()).match(
                        "il fruitore tenta di modificare la finalità inserendo \"Motivazione https://example.org\""
                                + " in una risposta a testo libero dell'analisi del rischio e lasciando validi gli altri dati");

        org.assertj.core.api.Assertions.assertThat(arguments).isNotNull().hasSize(2);
        org.assertj.core.api.Assertions.assertThat(arguments.get(0).getValue()).isSameAs(purpose);
        org.assertj.core.api.Assertions.assertThat(arguments.get(1).getValue())
                .isEqualTo("Motivazione https://example.org");
        verifyNoInteractions(interopJourney, userSession, currentChannel);
    }
}

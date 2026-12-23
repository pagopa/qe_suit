package it.pagopa.send.suite.contract.comunicazionibonarie;

import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.ApiClient;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.NewCampaignRequestV1;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchConfigurationRequest;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchConfigurationResponse;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchConfigurationResponse.SourcesEnum;
import it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchMode;
import it.pagopa.send.pncampaigns.infrastructure.PnCampaignsB2bRequestFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchConfigurationResponse.SourcesEnum.GENERAL;
import static it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchConfigurationResponse.SourcesEnum.SPECIAL;
import static it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchMode.ONLY_SENDER;
import static it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchMode.REGISTRIES_SENDER;
import static it.pagopa.send.generated.openapi.clients.pncampaignsb2b.model.PhysicalAddressSearchMode.SENDER_REGISTRIES;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contratto del campo {@code physicalAddressSearchConfiguration} di pn-campaign (PN-22490).
 * <p>
 * La campagna si crea solo per verificare il campo: gli altri controlli della creazione (campi obbligatori, workflow,
 * autorizzazioni, stati) sono di QA-20158. Le campagne restano in DRAFT, riconoscibili dal prefisso dell'id.
 * <p>
 * Attesi dalla SRS "Gestione recapiti fisici per campagna": {@code sources} deriva da {@code mode} nell'ordine di
 * WI-COMBO-RECF-1.2, senza politica vale {@code SENDER_REGISTRIES} e {@code mode} e' obbligatorio con un enum chiuso.
 */
@Tag("work-item:QA-20160")
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class}, properties = "spring.profiles.include=junit")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class PnCampaignsB2bPhysicalAddressContractTest {

    private static final String TITLE = "QE contratto recapiti fisici";

    private final ApiClient apiClient;
    private final PnCampaignsB2bRequestFactory requestFactory;
    private final CurrentUserSession currentUserSession;
    private final User sender;
    private final String workflowId;
    private final String taxonomyCode;

    public PnCampaignsB2bPhysicalAddressContractTest(
            @Qualifier("pnCampaignsB2bApiClient") ApiClient apiClient,
            PnCampaignsB2bRequestFactory requestFactory,
            CurrentUserSession currentUserSession,
            UserProvider userProvider,
            // la politica vale solo per i workflow con uno step analogico
            @Value("${pn.campaign.contract.analog-workflow-id:}") String workflowId,
            @Value("${pn.campaign.contract.taxonomy-code:}") String taxonomyCode
    ) {
        this.apiClient = apiClient;
        this.requestFactory = requestFactory;
        this.currentUserSession = currentUserSession;
        this.sender = userProvider.resolve(UserAlias.COMUNE_1);
        this.workflowId = workflowId;
        this.taxonomyCode = taxonomyCode;
    }

    @BeforeEach
    void setUp() {
        assertThat(workflowId).as("pn.campaign.contract.analog-workflow-id").isNotBlank();
        assertThat(taxonomyCode).as("pn.campaign.contract.taxonomy-code").isNotBlank();
        currentUserSession.setUser(sender);
    }

    static Stream<Arguments> sourcesByMode() {
        return Stream.of(
                Arguments.of(ONLY_SENDER, List.of(SPECIAL)),
                Arguments.of(SENDER_REGISTRIES, List.of(SPECIAL, GENERAL)),
                Arguments.of(REGISTRIES_SENDER, List.of(GENERAL, SPECIAL))
        );
    }

    @ParameterizedTest(name = "mode {0} -> sources {1}")
    @MethodSource("sourcesByMode")
    void shouldDeriveSourcesFromMode(PhysicalAddressSearchMode mode, List<SourcesEnum> expectedSources) {
        String campaignId = createCampaign(newCampaign()
                .physicalAddressSearchConfiguration(new PhysicalAddressSearchConfigurationRequest().mode(mode)));

        assertConfiguration(campaignId, mode, expectedSources);
    }

    @Test
    void shouldApplyDefaultWhenConfigurationIsMissing() {
        String campaignId = createCampaign(newCampaign());

        assertConfiguration(campaignId, SENDER_REGISTRIES, List.of(SPECIAL, GENERAL));
    }

    static Stream<Arguments> invalidConfigurations() {
        return Stream.of(
                Arguments.of("mode assente", Map.of()),
                Arguments.of("mode fuori enum", Map.of("mode", "UNKNOWN"))
        );
    }

    /** Body scritto a mano: il modello generato valorizza da solo {@code mode} con il default e non ammette altri valori. */
    @ParameterizedTest(name = "{0} -> 400")
    @MethodSource("invalidConfigurations")
    void shouldRejectInvalidConfiguration(String description, Map<String, String> configuration) {
        Map<String, Object> body = Map.of(
                "campaignId", requestFactory.newCampaignId(),
                "title", TITLE,
                "workflowId", workflowId,
                "taxonomyCode", taxonomyCode,
                "physicalAddressSearchConfiguration", configuration
        );

        int status = apiClient.campaign().createNewCampaignV1()
                .xPagopaPnCxIdHeader(sender.getOrganizationId())
                .reqSpec(spec -> spec.setBody(body))
                .execute(response -> response.statusCode());

        assertThat(status).as(description).isEqualTo(400);
    }

    private NewCampaignRequestV1 newCampaign() {
        return requestFactory.newCampaignRequest(requestFactory.newCampaignId(), TITLE, workflowId, taxonomyCode);
    }

    /** Restituisce l'id della risposta: la SRS della Fase 1 lo descrive come generato dal sistema. */
    private String createCampaign(NewCampaignRequestV1 request) {
        return apiClient.campaign().createNewCampaignV1()
                .xPagopaPnCxIdHeader(sender.getOrganizationId())
                .body(request)
                .executeAs(response -> response.then().statusCode(201).extract().response())
                .getCampaignId();
    }

    private void assertConfiguration(String campaignId, PhysicalAddressSearchMode mode, List<SourcesEnum> sources) {
        PhysicalAddressSearchConfigurationResponse configuration = apiClient.campaign().getCampaignV1()
                .xPagopaPnCxIdHeader(sender.getOrganizationId())
                .campaignIdPath(campaignId)
                .executeAs(response -> response.then().statusCode(200).extract().response())
                .getPhysicalAddressSearchConfiguration();

        assertThat(configuration).as("physicalAddressSearchConfiguration").isNotNull();
        assertThat(configuration.getMode()).as("mode").isEqualTo(mode);
        assertThat(configuration.getSources()).as("sources").containsExactlyElementsOf(sources);
    }
}

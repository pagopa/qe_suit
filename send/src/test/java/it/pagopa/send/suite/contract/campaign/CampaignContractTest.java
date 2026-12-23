package it.pagopa.send.suite.contract.campaign;

import io.restassured.response.Response;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.campaign.infrastructure.CampaignRequestFactory;
import it.pagopa.send.campaign.infrastructure.CampaignRequestFactory.CampaignQuery;
import it.pagopa.send.campaign.infrastructure.CampaignRequestFactory.CampaignsBySenderQuery;
import it.pagopa.send.campaign.infrastructure.config.CampaignApiContractConfig;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.ApiClient;
import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.api.CampaignStatisticsApi.GetCampaignStatisticsOper;
import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.api.CampaignsApi.GetCampaignOper;
import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.api.CampaignsApi.GetCampaignsBySenderOper;
import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.model.Campaign;
import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.model.CampaignSearchResponse;
import it.pagopa.send.generated.openapi.clients.informal.statisticscampaign.model.CampaignStatisticsResponse;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Contract test base delle API private di pn-campaign ({@code api-private.yaml}). Per ogni operazione: un caso
 * positivo (200, corpo deserializzabile) e il fuzzing dei parametri. Il fuzzer genera solo mutazioni, quindi il
 * caso positivo e' un {@code @Test} a parte.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, CampaignApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class CampaignContractTest {

    private static final UserAlias SENDER = UserAlias.COMUNE_1;
    private static final Consumer<Response> OK = response -> response.then().statusCode(200);
    private static final Consumer<Response> VALIDATION_ERROR = response -> response.then().statusCode(400);
    private static final Consumer<Response> NOT_FOUND = response -> response.then().statusCode(404);

    /**
     * Lo yaml non pone vincoli su {@code campaignId}: ogni valore sconosciuto e' una campagna inesistente.
     */
    // TODO: verificare sull'ambiente gli scenari che gateway/WAF possono bloccare prima del servizio (403/400/414)
    private static final List<FuzzScenario> UNKNOWN_CAMPAIGN_ID = List.of(
            FuzzScenario.REPLACED_WITH_EMPTY_STRING,
            FuzzScenario.REPLACED_WITH_BLANK_STRING,
            FuzzScenario.REPLACED_WITH_LONG_STRING,
            FuzzScenario.REPLACED_WITH_SQL_INJECTION,
            FuzzScenario.REPLACED_WITH_URL_INJECTION,
            FuzzScenario.REPLACED_WITH_XSS,
            FuzzScenario.REPLACED_WITH_WRONG_TYPE_NUMBER
    );

    /**
     * Sull'intero oggetto query significa "nessun parametro inviato": sono tutti opzionali, quindi 200.
     */
    private static final List<FuzzScenario> ABSENT = List.of(FuzzScenario.REPLACED_WITH_NULL, FuzzScenario.REMOVED);

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final CampaignRequestFactory requestFactory;
    private final CurrentUserSession currentUserSession;
    private final UserProvider userProvider;

    public CampaignContractTest(
            @Qualifier("campaignApiClient") ApiClient apiClient,
            @Qualifier("campaignHttpContractValidator") SendHttpContractValidator validator,
            CampaignRequestFactory requestFactory,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.requestFactory = requestFactory;
        this.currentUserSession = currentUserSession;
        this.userProvider = userProvider;
    }

    // GET /campaign-private/campaigns

    @Test
    void getCampaignsBySenderOk() {
        authenticate();
        CampaignSearchResponse body = campaignsBySender()
                .execute(r -> r.then().statusCode(200).extract().response())
                .as(CampaignSearchResponse.class);
        assertNotNull(body.getResultsPage());
        assertNotNull(body.getMoreResult());
    }

    @TestFactory
    Stream<DynamicTest> getCampaignsBySender() {
        return validator.as(SENDER)
                .apiCall(this::campaignsBySender)
                .queryParams(requestFactory::campaignsBySenderQuery)
                .scenario(ABSENT, OK)
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, List.of(CampaignsBySenderQuery::getSize))
                .tests();
    }

    // GET /campaign-private/campaigns/{campaignId}

    @Test
    void getCampaignOk() {
        authenticate();
        Campaign body = campaign()
                .campaignIdPath(requestFactory.campaignId())
                .execute(r -> r.then().statusCode(200).extract().response())
                .as(Campaign.class);
        assertEquals(requestFactory.campaignId(), body.getCampaignId());
        assertEquals(senderId(), String.valueOf(body.getSenderId()));
    }

    // TODO: strongly=1 e' atteso 400 da contratto, ma il binding Spring potrebbe accettarlo come true (200)
    @TestFactory
    Stream<DynamicTest> getCampaign() {
        return validator.as(SENDER)
                .apiCall(this::campaign)
                .pathParams(requestFactory::campaignIdPathParams)
                .scenario(UNKNOWN_CAMPAIGN_ID, NOT_FOUND)
                .queryParams(requestFactory::campaignQuery)
                .scenario(ABSENT, OK)
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, List.of(CampaignQuery::getStrongly))
                .tests();
    }

    // GET /workflow-private/informal/{campaignId}/statistics

    @Test
    void getCampaignStatisticsOk() {
        authenticate();
        CampaignStatisticsResponse body = campaignStatistics()
                .campaignIdPath(requestFactory.campaignId())
                .execute(r -> r.then().statusCode(200).extract().response())
                .as(CampaignStatisticsResponse.class);
        assertEquals(requestFactory.campaignId(), body.getCampaignId());
        assertNotNull(body.getStats());
        assertNotNull(body.getLastCompletedTimestamp());
    }

    @TestFactory
    Stream<DynamicTest> getCampaignStatistics() {
        return validator.as(SENDER)
                .apiCall(this::campaignStatistics)
                .pathParams(requestFactory::campaignIdPathParams)
                .scenario(UNKNOWN_CAMPAIGN_ID, NOT_FOUND)
                .tests();
    }

    // TODO: senderId e' "in: path" nello yaml ma i due path non contengono {senderId}. Il metodo generato
    //  senderIdPath(...) farebbe fallire RestAssured prima della chiamata, quindi qui si invia in query.
    //  Confermare con il team pn-campaign; corretto lo yaml, usare senderIdQuery(...) e aggiungerlo al fuzzing.
    private GetCampaignsBySenderOper campaignsBySender() {
        return apiClient.campaigns().getCampaignsBySender()
                .reqSpec(spec -> spec.addQueryParam("senderId", senderId()));
    }

    private GetCampaignOper campaign() {
        return apiClient.campaigns().getCampaign()
                .reqSpec(spec -> spec.addQueryParam("senderId", senderId()));
    }

    // TODO: confermare che x-pagopa-pn-cx-id sia l'organizationId dell'ente (senderId)
    private GetCampaignStatisticsOper campaignStatistics() {
        return apiClient.campaignStatistics().getCampaignStatistics()
                .xPagopaPnCxIdHeader(senderId());
    }

    private String senderId() {
        return userProvider.resolve(SENDER).getOrganizationId();
    }

    private void authenticate() {
        currentUserSession.setUser(userProvider.resolve(SENDER));
    }
}

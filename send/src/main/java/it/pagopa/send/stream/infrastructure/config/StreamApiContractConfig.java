package it.pagopa.send.stream.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.HttpContractPolicy;
import it.pagopa.infrastructure.contract.http.HttpContractValidator;
import it.pagopa.infrastructure.fuzzing.FuzzEngine;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.infrastructure.fuzzing.PersonalDataSample;
import it.pagopa.infrastructure.objectgraph.ObjectGraphDecomposer;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.stream.infrastructure.StreamCreatedTracker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.function.Consumer;

/**
 * Contract test pn-stream v3.0: scenari standard a 400, NIL uuid 404, XSS 403 (WAF). Lo spec
 * dichiara 204 per remove e 200 per tutte le altre operazioni, da qui le policy distinte; la policy
 * di create traccia ogni risposta per rimuovere gli stream creati (limite di 10 stream per PA).
 */
@Configuration(proxyBeanMethods = false)
public class StreamApiContractConfig {

    public static final int DEFAULT_SUCCESS_STATUS_CODE = 200;
    public static final int REMOVE_SUCCESS_STATUS_CODE = 204;

    private static final List<FuzzScenario> VALIDATION_ERROR_SCENARIOS = List.of(
            FuzzScenario.REPLACED_WITH_NULL,
            FuzzScenario.REMOVED,
            FuzzScenario.REPLACED_WITH_EMPTY_STRING,
            FuzzScenario.REPLACED_WITH_BLANK_STRING,
            FuzzScenario.REPLACED_WITH_LONG_STRING,
            FuzzScenario.REPLACED_WITH_SQL_INJECTION,
            FuzzScenario.REPLACED_WITH_URL_INJECTION,
            FuzzScenario.REPLACED_WITH_WRONG_TYPE_STRING,
            FuzzScenario.REPLACED_WITH_WRONG_TYPE_NUMBER,
            FuzzScenario.REPLACED_WITH_WRONG_TYPE_DECIMAL,
            FuzzScenario.REPLACED_WITH_ZERO,
            FuzzScenario.REPLACED_WITH_NEGATIVE_VALUE,
            FuzzScenario.REPLACED_WITH_MIN_VALUE,
            FuzzScenario.REPLACED_WITH_MAX_VALUE,
            FuzzScenario.REPLACED_WITH_MALFORMED_UUID,
            FuzzScenario.REPLACED_WITH_UNKNOWN_ENUM
    );

    @Bean("streamApiContractPolicy")
    HttpContractPolicy streamApiContractPolicy() {
        return HttpContractPolicy.builder()
                .successStatus(DEFAULT_SUCCESS_STATUS_CODE)
                .scenarioStatus(VALIDATION_ERROR_SCENARIOS, 400)
                .skipScenario(PersonalDataSample.scenarios())
                .scenarioStatus(FuzzScenario.REPLACED_WITH_NIL_UUID, 404)
                .scenarioStatus(FuzzScenario.REPLACED_WITH_XSS, 403)
                .build();
    }

    @Bean("streamRemoveApiContractPolicy")
    HttpContractPolicy streamRemoveApiContractPolicy() {
        return HttpContractPolicy.builder()
                .successStatus(REMOVE_SUCCESS_STATUS_CODE)
                .scenarioStatus(VALIDATION_ERROR_SCENARIOS, 400)
                .skipScenario(PersonalDataSample.scenarios())
                .scenarioStatus(FuzzScenario.REPLACED_WITH_NIL_UUID, 404)
                .scenarioStatus(FuzzScenario.REPLACED_WITH_XSS, 403)
                .build();
    }

    @Bean("streamCreateApiContractPolicy")
    HttpContractPolicy streamCreateApiContractPolicy(StreamCreatedTracker createdTracker) {
        return HttpContractPolicy.builder()
                .success(createdTracker.tracking(status(DEFAULT_SUCCESS_STATUS_CODE)))
                .scenario(VALIDATION_ERROR_SCENARIOS, createdTracker.tracking(status(400)))
                .skipScenario(PersonalDataSample.scenarios())
                .scenario(FuzzScenario.REPLACED_WITH_NIL_UUID, createdTracker.tracking(status(404)))
                .scenario(FuzzScenario.REPLACED_WITH_XSS, createdTracker.tracking(status(403)))
                .build();
    }

    @Bean("streamHttpContractValidator")
    SendHttpContractValidator streamHttpContractValidator(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            @Qualifier("streamApiContractPolicy") HttpContractPolicy policy,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        HttpContractValidator contract = new HttpContractValidator(
                objectMapper, payloadFuzzEngine, pathParamsFuzzEngine, queryParamsFuzzEngine, objectGraphDecomposer, policy);
        return new SendHttpContractValidator(contract, currentUserSession, userProvider);
    }

    @Bean("streamCreateHttpContractValidator")
    SendHttpContractValidator streamCreateHttpContractValidator(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            @Qualifier("streamCreateApiContractPolicy") HttpContractPolicy policy,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        HttpContractValidator contract = new HttpContractValidator(
                objectMapper, payloadFuzzEngine, pathParamsFuzzEngine, queryParamsFuzzEngine, objectGraphDecomposer, policy);
        return new SendHttpContractValidator(contract, currentUserSession, userProvider);
    }

    @Bean("streamRemoveHttpContractValidator")
    SendHttpContractValidator streamRemoveHttpContractValidator(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            @Qualifier("streamRemoveApiContractPolicy") HttpContractPolicy policy,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        HttpContractValidator contract = new HttpContractValidator(
                objectMapper, payloadFuzzEngine, pathParamsFuzzEngine, queryParamsFuzzEngine, objectGraphDecomposer, policy);
        return new SendHttpContractValidator(contract, currentUserSession, userProvider);
    }

    private static Consumer<Response> status(int status) {
        return response -> response.then().statusCode(status);
    }
}

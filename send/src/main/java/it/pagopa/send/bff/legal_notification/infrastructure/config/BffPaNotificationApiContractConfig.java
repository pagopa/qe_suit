package it.pagopa.send.bff.legal_notification.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.infrastructure.contract.http.HttpContractPolicy;
import it.pagopa.infrastructure.contract.http.HttpContractValidator;
import it.pagopa.infrastructure.fuzzing.FuzzEngine;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.infrastructure.objectgraph.ObjectGraphDecomposer;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.EnumSet;
import java.util.List;

/**
 * Validator dei contract test delle API BFF mittente ({@code api-external-pn-bff-pa-notifications.yaml}).
 * Due validator qualificati con la stessa policy e un diverso status di successo: 200 per ricerca, letture
 * e preload, 202 per invio e annullamento notifica.
 * <p>
 * Policy: 400 per gli scenari di validazione, 403 per XSS e SQL injection (bloccati dal WAF prima del
 * BFF), 404 per uno UUID valido ma inesistente. Le differenze di un campo si dichiarano nel test.
 */
@Configuration(proxyBeanMethods = false)
public class BffPaNotificationApiContractConfig {

    private static final List<FuzzScenario> WAF_BLOCKED = List.of(
            FuzzScenario.REPLACED_WITH_XSS,
            FuzzScenario.REPLACED_WITH_SQL_INJECTION
    );
    private static final List<FuzzScenario> VALIDATION_ERROR = EnumSet.allOf(FuzzScenario.class).stream()
            .filter(scenario -> !WAF_BLOCKED.contains(scenario) && scenario != FuzzScenario.REPLACED_WITH_NIL_UUID)
            .toList();

    @Bean("bffPaNotificationHttpContractValidator")
    SendHttpContractValidator bffPaNotificationHttpContractValidator(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        return validator(200, objectMapper, payloadFuzzEngine, pathParamsFuzzEngine, queryParamsFuzzEngine,
                objectGraphDecomposer, currentUserSession, userProvider);
    }

    @Bean("bffPaNotificationAcceptedHttpContractValidator")
    SendHttpContractValidator bffPaNotificationAcceptedHttpContractValidator(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        return validator(202, objectMapper, payloadFuzzEngine, pathParamsFuzzEngine, queryParamsFuzzEngine,
                objectGraphDecomposer, currentUserSession, userProvider);
    }

    private static SendHttpContractValidator validator(
            int successStatus,
            ObjectMapper objectMapper,
            FuzzEngine payloadFuzzEngine,
            FuzzEngine pathParamsFuzzEngine,
            FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        HttpContractPolicy policy = HttpContractPolicy.builder()
                .successStatus(successStatus)
                .scenarioStatus(VALIDATION_ERROR, 400)
                .scenarioStatus(WAF_BLOCKED, 403)
                .scenarioStatus(FuzzScenario.REPLACED_WITH_NIL_UUID, 404)
                .build();
        HttpContractValidator contract = new HttpContractValidator(objectMapper, payloadFuzzEngine, pathParamsFuzzEngine,
                queryParamsFuzzEngine, objectGraphDecomposer, policy);
        return new SendHttpContractValidator(contract, currentUserSession, userProvider);
    }
}

package it.pagopa.send.bff.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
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

import java.util.List;
import java.util.function.Consumer;

@Configuration(proxyBeanMethods = false)
public class BffApiContractConfig {

    public static final int SUCCESS_STATUS = 200;
    public static final int ACCEPTED_STATUS = 202;
    public static final int VALIDATION_ERROR_STATUS = 400;
    /** Status del WAF davanti al BFF, che blocca la richiesta prima che arrivi al microservizio. */
    public static final int WAF_BLOCKED_STATUS = 403;
    public static final int NOT_FOUND_STATUS = 404;
    /**
     * Status dell'API Gateway per un path senza rotta, es. un segmento vuoto ({@code /sent//cancel}):
     * 403 {@code {"message":"Invalid key=value pair (missing equal-sign) in Authorization header ..."}}
     * ({@code Missing Authentication Token} senza token), prima che la richiesta arrivi al BFF.
     */
    public static final int NO_ROUTE_STATUS = 403;
    /** Status dell'API Gateway per un URI troppo lungo ({@code {"message":"Request URI too long"}}). */
    public static final int URI_TOO_LONG_STATUS = 414;

    /**
     * Scenari che il BFF rifiuta in validazione: tutti tranne quelli bloccati dal WAF
     * ({@link #WAF_BLOCKED_SCENARIOS}) e NIL UUID (identificativo valido ma inesistente).
     */
    public static final List<FuzzScenario> VALIDATION_ERROR_SCENARIOS = List.of(
            FuzzScenario.REPLACED_WITH_NULL,
            FuzzScenario.REMOVED,
            FuzzScenario.REPLACED_WITH_EMPTY_STRING,
            FuzzScenario.REPLACED_WITH_BLANK_STRING,
            FuzzScenario.REPLACED_WITH_LONG_STRING,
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

    /**
     * Scenari bloccati dal WAF ({@code 403 {"message":"Forbidden"}}) prima che la richiesta arrivi al BFF:
     * XSS e SQL injection (osservato al primo run su tutti i campi stringa del body del preload).
     */
    public static final List<FuzzScenario> WAF_BLOCKED_SCENARIOS = List.of(
            FuzzScenario.REPLACED_WITH_XSS,
            FuzzScenario.REPLACED_WITH_SQL_INJECTION
    );

    /**
     * Validator della modalita' autorizzazione ({@code SendHttpContractValidator.as(List<UserAlias>)}),
     * che verifica uno status esatto dichiarato dal test e non consulta la policy. I contract test di
     * fuzzing usano invece {@link BffContractValidatorFactory}, con lo status di successo
     * dell'operazione.
     */
    @Bean("bffApiContract")
    HttpContractValidator bffApiContract(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            @Qualifier("bffApiContractPolicy") HttpContractPolicy bffApiContractPolicy
    ) {
        return new HttpContractValidator(
                objectMapper,
                payloadFuzzEngine,
                pathParamsFuzzEngine,
                queryParamsFuzzEngine,
                objectGraphDecomposer,
                bffApiContractPolicy
        );
    }

    @Bean
    SendHttpContractValidator sendHttpContractValidator(
            @Qualifier("bffApiContract") HttpContractValidator bffApiContract,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        return new SendHttpContractValidator(bffApiContract, currentUserSession, userProvider);
    }

    /**
     * Policy delle operazioni BFF con successo 200.
     */
    @Bean("bffApiContractPolicy")
    HttpContractPolicy bffApiContractPolicy() {
        return policy(SUCCESS_STATUS);
    }

    /**
     * Aspettative di default delle API BFF, da affinare per campo con {@code targets(...)} nel test:
     * <ul>
     *   <li>richiesta valida: lo status di successo dell'operazione (200, o 202 per invio e annullamento notifica);</li>
     *   <li>{@link #VALIDATION_ERROR_SCENARIOS}: 400;</li>
     *   <li>{@link #WAF_BLOCKED_SCENARIOS}: 403, bloccati dal WAF prima del BFF;</li>
     *   <li>NIL UUID: 404, identificativo ben formato ma inesistente.</li>
     * </ul>
     */
    public static HttpContractPolicy policy(int successStatus) {
        return HttpContractPolicy.builder()
                .success(status(successStatus))
                .scenario(VALIDATION_ERROR_SCENARIOS, status(VALIDATION_ERROR_STATUS))
                .scenario(WAF_BLOCKED_SCENARIOS, status(WAF_BLOCKED_STATUS))
                .scenario(FuzzScenario.REPLACED_WITH_NIL_UUID, status(NOT_FOUND_STATUS))
                .build();
    }

    public static Consumer<Response> status(int status) {
        return response -> response.then().statusCode(status);
    }
}

package it.pagopa.send.bff.infrastructure.config;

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

import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.in;

/**
 * Contract test di fuzzing sulle API delle deleghe ({@code /bff/v1/mandate}). Policy separata da
 * {@code bffApiContractPolicy} perché le operazioni rispondono con success diversi (201 alla creazione, 204 ai cambi
 * di stato, 200 alle letture) e perché le regole sui campi della delega ({@code dateto}, {@code verificationCode})
 * vanno calibrate senza toccare le attese sulle notifiche.
 */
@Configuration(proxyBeanMethods = false)
public class BffMandateApiContractConfig {

    public static final Set<Integer> SUCCESS_STATUS_CODES = Set.of(200, 201, 204);

    @Bean("mandateApiContract")
    HttpContractValidator mandateApiContract(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            @Qualifier("mandateApiContractPolicy") HttpContractPolicy mandateApiContractPolicy
    ) {
        return new HttpContractValidator(
                objectMapper,
                payloadFuzzEngine,
                pathParamsFuzzEngine,
                objectGraphDecomposer,
                mandateApiContractPolicy
        );
    }

    @Bean("mandateSendHttpContractValidator")
    SendHttpContractValidator mandateSendHttpContractValidator(
            @Qualifier("mandateApiContract") HttpContractValidator mandateApiContract,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        return new SendHttpContractValidator(mandateApiContract, currentUserSession, userProvider);
    }

    /**
     * Attesa di default: ogni mutazione è respinta con 400. Le eccezioni per campo (opzionali, path param) sono
     * dichiarate nel test con {@code targets(...)}.
     */
    @Bean("mandateApiContractPolicy")
    HttpContractPolicy mandateApiContractPolicy() {
        return HttpContractPolicy.builder()
                .success(response -> response.then().statusCode(in(SUCCESS_STATUS_CODES)))
                .scenarioStatus(List.of(FuzzScenario.values()), 400)
                .build();
    }
}

package it.pagopa.send.deliverypa.infrastructure.config;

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

@Configuration(proxyBeanMethods = false)
public class DeliveryExternalPaApiContractConfig {

    @Bean("deliveryExternalPaApiContract")
    HttpContractValidator deliveryExternalPaApiContract(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            @Qualifier("deliveryExternalPaApiContractPolicy") HttpContractPolicy policy
    ) {
        return new HttpContractValidator(
                objectMapper,
                payloadFuzzEngine,
                pathParamsFuzzEngine,
                queryParamsFuzzEngine,
                objectGraphDecomposer,
                policy
        );
    }

    @Bean("deliveryExternalPaHttpContractValidator")
    SendHttpContractValidator deliveryExternalPaHttpContractValidator(
            @Qualifier("deliveryExternalPaApiContract") HttpContractValidator contract,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        return new SendHttpContractValidator(
                contract,
                currentUserSession,
                userProvider
        );
    }

    @Bean("deliveryExternalPaApiContractPolicy")
    HttpContractPolicy deliveryExternalPaApiContractPolicy() {
        return HttpContractPolicy.builder()
                .success(r -> org.assertj.core.api.Assertions
                        .assertThat(r.getStatusCode()).isIn(200, 202, 204))
                .scenarioStatus(List.of(FuzzScenario.values()), 400)
                .build();
    }
}
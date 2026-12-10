package it.pagopa.interop.bff.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.contract.http.HttpContractPolicy;
import it.pagopa.infrastructure.contract.http.HttpContractValidator;
import it.pagopa.infrastructure.fuzzing.FuzzEngine;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.infrastructure.fuzzing.PersonalDataSample;
import it.pagopa.infrastructure.objectgraph.ObjectGraphDecomposer;
import it.pagopa.interop.common.infrastructure.contract.InteropHttpContractValidator;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class BffApiContractConfig {
    public static final int DEFAULT_SUCCESS_STATUS_CODE = 200;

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

    @Bean("bffInteropHttpContractValidator")
    InteropHttpContractValidator interopHttpContractValidator(
            @Qualifier("bffApiContract") HttpContractValidator bffApiContract,
            @Qualifier("userAuthSession") AuthSession authSession,
            ObjectProvider<CurrentChannel<Channel>> currentChannel
    ) {
        return new InteropHttpContractValidator(bffApiContract, authSession, Channel.BFF, currentChannel);
    }

    @Bean("bffApiContractPolicy")
    HttpContractPolicy bffApiContractPolicy() {
        return HttpContractPolicy.builder()
                .successStatus(DEFAULT_SUCCESS_STATUS_CODE)
                .scenarioStatus(List.of(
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
                ), 400)
                .scenarioStatus(PersonalDataSample.scenarios(), 400)
                .onlyOnDeclaredTargets(PersonalDataSample.scenarios())
                .skipScenario(FuzzScenario.REPLACED_WITH_SQL_INJECTION)
                .scenarioStatus(FuzzScenario.REPLACED_WITH_NIL_UUID, 404)
                .scenarioStatus(FuzzScenario.REPLACED_WITH_XSS, 403)
                .build();
    }
}
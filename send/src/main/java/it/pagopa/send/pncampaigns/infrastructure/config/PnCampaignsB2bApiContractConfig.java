package it.pagopa.send.pncampaigns.infrastructure.config;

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

import java.util.Arrays;
import java.util.List;

@Configuration(proxyBeanMethods = false)
public class PnCampaignsB2bApiContractConfig {

    private static final List<FuzzScenario> ACTIVE_SCENARIOS = List.of(
            FuzzScenario.REMOVED,
            FuzzScenario.REPLACED_WITH_NULL
    );

    @Bean("pnCampaignsB2bApiContract")
    HttpContractValidator pnCampaignsB2bApiContract(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            @Qualifier("pnCampaignsB2bApiContractPolicy") HttpContractPolicy policy
    ) {
        return new HttpContractValidator(
                objectMapper, payloadFuzzEngine, pathParamsFuzzEngine, queryParamsFuzzEngine, objectGraphDecomposer, policy);
    }

    @Bean("pnCampaignsB2bHttpContractValidator")
    SendHttpContractValidator pnCampaignsB2bHttpContractValidator(
            @Qualifier("pnCampaignsB2bApiContract") HttpContractValidator contract,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        return new SendHttpContractValidator(contract, currentUserSession, userProvider);
    }

    @Bean("pnCampaignsB2bApiContractPolicy")
    HttpContractPolicy pnCampaignsB2bApiContractPolicy() {
        List<FuzzScenario> skippedScenarios = Arrays.stream(FuzzScenario.values())
                .filter(scenario -> !ACTIVE_SCENARIOS.contains(scenario))
                .toList();

        return HttpContractPolicy.builder()
                .successStatus(201)
                .scenarioStatus(ACTIVE_SCENARIOS, 400)
                .skipScenario(skippedScenarios)
                .build();
    }
}

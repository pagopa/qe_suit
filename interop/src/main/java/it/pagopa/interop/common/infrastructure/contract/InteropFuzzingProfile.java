package it.pagopa.interop.common.infrastructure.contract;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.infrastructure.fuzzing.FuzzCasePlanner;
import it.pagopa.infrastructure.fuzzing.FuzzingProfile;
import it.pagopa.infrastructure.fuzzing.NullAndMissingRule;
import it.pagopa.infrastructure.fuzzing.PersonalDataRule;
import it.pagopa.infrastructure.fuzzing.ScalarRule;

import java.util.List;

/**
 * Baseline Interop fuzzing configuration used by the PST generator and by the Spring runtime.
 * The runtime payload planner adds {@link PersonalDataRule}, which is deliberately absent from
 * {@link #payloadPlanner()} and therefore from PST generation.
 * Must stay instantiable without Spring and without external services.
 */
public final class InteropFuzzingProfile implements FuzzingProfile {

    private final ObjectMapper objectMapper;
    private final NullAndMissingRule nullAndMissingRule;
    private final ScalarRule scalarRule;
    private final FuzzCasePlanner payloadPlanner;
    private final FuzzCasePlanner runtimePayloadPlanner;
    private final FuzzCasePlanner pathParamsPlanner;
    private final FuzzCasePlanner queryParamsPlanner;

    public InteropFuzzingProfile() {
        this.objectMapper = new ObjectMapper();
        this.nullAndMissingRule = new NullAndMissingRule();
        this.scalarRule = new ScalarRule();
        this.payloadPlanner = new FuzzCasePlanner(List.of(nullAndMissingRule, scalarRule));
        this.runtimePayloadPlanner = new FuzzCasePlanner(List.of(nullAndMissingRule, scalarRule, new PersonalDataRule()));
        this.pathParamsPlanner = new FuzzCasePlanner(List.of(scalarRule));
        // Query parameters are mostly optional by contract: removal and null are legitimate
        // scenarios there, unlike for path parameters.
        this.queryParamsPlanner = new FuzzCasePlanner(List.of(nullAndMissingRule, scalarRule));
    }

    @Override
    public ObjectMapper objectMapper() {
        return objectMapper;
    }

    @Override
    public FuzzCasePlanner payloadPlanner() {
        return payloadPlanner;
    }

    /**
     * Payload planner used by the runtime contract tests: {@link #payloadPlanner()} plus personal-data mutations.
     */
    public FuzzCasePlanner runtimePayloadPlanner() {
        return runtimePayloadPlanner;
    }

    @Override
    public FuzzCasePlanner pathParamsPlanner() {
        return pathParamsPlanner;
    }

    @Override
    public FuzzCasePlanner queryParamsPlanner() {
        return queryParamsPlanner;
    }

    public NullAndMissingRule nullAndMissingRule() {
        return nullAndMissingRule;
    }

    public ScalarRule scalarRule() {
        return scalarRule;
    }
}

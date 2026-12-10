package it.pagopa.infrastructure.fuzzing;

import it.pagopa.utils.RandomUtils;

import java.util.Arrays;
import java.util.List;

/**
 * Catalog of personal-data test samples. Each constant links the expected detector category
 * (the enum name, also used as the M2M category token) to a {@link FuzzScenario} and a base sample.
 * {@link PersonalDataRule} decides where to generate mutations; this catalog supplies their values.
 * The derived scenario list lets product policies configure, restrict to declared targets, or skip
 * the whole group without maintaining separate lists of scenario IDs.
 */
public enum PersonalDataSample {
    EMAIL_ADDRESS(FuzzScenario.REPLACED_WITH_EMAIL, "pii@example.test"),
    IT_FISCAL_CODE(FuzzScenario.REPLACED_WITH_TAX_CODE, "RSSMRA80A01H501U"),
    IT_VAT_CODE(FuzzScenario.REPLACED_WITH_VAT_CODE, "00000000018"),
    IT_IBAN_CODE(FuzzScenario.REPLACED_WITH_IBAN, "IT30L0000000000000000000000"),
    CREDIT_CARD(FuzzScenario.REPLACED_WITH_CREDIT_CARD, "4242424242424242"),
    IT_PHONE_NUMBER(FuzzScenario.REPLACED_WITH_PHONE_NUMBER, "+393123456789"),
    IT_CIE(FuzzScenario.REPLACED_WITH_CIE, "CA00001AA"),
    IT_DRIVER_LICENSE(FuzzScenario.REPLACED_WITH_DRIVER_LICENSE, "U1QA00001X");

    private static final List<FuzzScenario> SCENARIOS = Arrays.stream(values())
            .map(PersonalDataSample::scenario)
            .toList();

    private final FuzzScenario scenario;
    private final String sample;

    PersonalDataSample(FuzzScenario scenario, String sample) {
        this.scenario = scenario;
        this.sample = sample;
    }

    public FuzzScenario scenario() {
        return scenario;
    }

    public String sample() {
        return sample;
    }

    /**
     * Appends a random suffix to reduce collisions between requests without changing the base
     * sample or the scenario ID. Uniqueness is not guaranteed.
     */
    public String uniqueValue() {
        return sample + " " + RandomUtils.randomAlphanumericName("PD", 15);
    }

    public static List<FuzzScenario> scenarios() {
        return SCENARIOS;
    }

    public static boolean isPersonalDataScenario(FuzzScenario scenario) {
        return SCENARIOS.contains(scenario);
    }
}

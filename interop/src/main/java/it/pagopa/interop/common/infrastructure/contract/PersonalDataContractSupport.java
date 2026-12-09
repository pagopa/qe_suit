package it.pagopa.interop.common.infrastructure.contract;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.HttpContractStages;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.PersonalDataSample;
import it.pagopa.interop.bff.eservice.infrastructure.BffPersonalDataProblemValidator;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataCategory;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.eservice.infrastructure.PersonalDataProblem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static it.pagopa.interop.common.eservice.domain.EServicePersonalDataField.DESCRIPTION;
import static it.pagopa.interop.common.eservice.domain.EServicePersonalDataField.NAME;

/**
 * Enables personal-data mutations only on the supplied e-service name and/or description targets.
 * Registers assertions for each permitted field and category: HTTP 400, error code {@code 001-0079},
 * and, for enriched responses, the expected field and category in BFF {@code userMessage} or M2M
 * {@code errors[].detail}. Other mutations and their expectations are unchanged.
 * BFF assertions expect the default Italian copy returned without an {@code Accept-Language} preference.
 */
public final class PersonalDataContractSupport {
    private static final Logger LOG = LoggerFactory.getLogger(PersonalDataContractSupport.class);
    private static final String PERSONAL_DATA_ERROR = "001-0079";

    // Replace these placeholders with the actual generic copies observed at execution time.
    static final String BFF_GENERIC = "__TODO_BFF_GENERIC_PERSONAL_DATA_IT__";
    static final String M2M_GENERIC = "__TODO_M2M_GENERIC_PERSONAL_DATA_DETAIL__";

    private PersonalDataContractSupport() {
    }

    public static <T> HttpContractStages.PayloadStage<T> bffBoth(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name, TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.BFF, Map.of(NAME, name, DESCRIPTION, description));
    }

    public static <T> HttpContractStages.PayloadStage<T> bffName(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name
    ) {
        return configure(stage, mapper, operation, Channel.BFF, Map.of(NAME, name));
    }

    public static <T> HttpContractStages.PayloadStage<T> bffDescription(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.BFF, Map.of(DESCRIPTION, description));
    }

    public static <T> HttpContractStages.PayloadStage<T> m2mBoth(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name, TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.M2M, Map.of(NAME, name, DESCRIPTION, description));
    }

    public static <T> HttpContractStages.PayloadStage<T> m2mName(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name
    ) {
        return configure(stage, mapper, operation, Channel.M2M, Map.of(NAME, name));
    }

    public static <T> HttpContractStages.PayloadStage<T> m2mDescription(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.M2M, Map.of(DESCRIPTION, description));
    }

    private static <T> HttpContractStages.PayloadStage<T> configure(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            Channel channel, Map<EServicePersonalDataField, TargetExpression<T>> targets
    ) {
        stage.allowPersonalDataAt(new ArrayList<>(targets.values()));
        for (var entry : targets.entrySet()) {
            for (PersonalDataSample sample : PersonalDataSample.values()) {
                Consumer<Response> expectation = channel == Channel.BFF
                        ? response -> assertBff(response, mapper, operation, entry.getKey(), sample)
                        : response -> assertM2m(response, mapper, operation, entry.getKey(), sample);
                stage.targets(sample.scenario(), expectation, List.of(entry.getValue()));
            }
        }
        return stage;
    }

    public static void assertBff(Response response, ObjectMapper mapper, String operation, EServicePersonalDataField field,
                                 PersonalDataSample sample) {
        JsonNode problem = personalDataProblem(response, mapper);
        JsonNode messageNode = problem.path("userMessage");
        if (!messageNode.isTextual() || messageNode.textValue().isBlank()) {
            throw new AssertionError("BFF personal-data Problem must contain a userMessage");
        }
        String message = messageNode.textValue();
        if (BffPersonalDataProblemValidator.matches(message, field,
                EServicePersonalDataCategory.valueOf(sample.name()))) {
            return;
        }
        if (message.equals(BFF_GENERIC)) {
            classificationNotVerified(operation, field, sample);
            return;
        }
        throw new AssertionError("Unexpected BFF personal-data message for field " + field.property()
                + " and scenario " + sample.scenario());
    }

    public static void assertM2m(Response response, ObjectMapper mapper, String operation, EServicePersonalDataField field,
                                 PersonalDataSample sample) {
        JsonNode problem = personalDataProblem(response, mapper);
        List<String> details = new ArrayList<>();
        for (JsonNode error : problem.path("errors")) {
            if (PERSONAL_DATA_ERROR.equals(error.path("code").textValue())) {
                details.add(error.path("detail").textValue());
            }
        }
        if (details.stream().anyMatch(detail -> matchesM2mDetail(detail, field, sample))) {
            return;
        }
        if (details.stream().allMatch(M2M_GENERIC::equals)) {
            classificationNotVerified(operation, field, sample);
            return;
        }
        throw new AssertionError("Unexpected M2M personal-data detail for field " + field.property()
                + " and scenario " + sample.scenario());
    }

    private static JsonNode personalDataProblem(Response response, ObjectMapper mapper) {
        return PersonalDataProblem.require(mapper, response.getStatusCode(), response.asString());
    }

    private static boolean matchesM2mDetail(String detail, EServicePersonalDataField field, PersonalDataSample sample) {
        String prefix = "The field \"" + field.property() + "\" contains personal data: ";
        String suffix = ". Remove this information and retry.";
        if (!detail.startsWith(prefix) || !detail.endsWith(suffix)) {
            return false;
        }
        String categories = detail.substring(prefix.length(), detail.length() - suffix.length());
        return List.of(categories.split(", ", -1)).contains(sample.name());
    }

    private static void classificationNotVerified(String operation, EServicePersonalDataField field, PersonalDataSample sample) {
        LOG.warn("Personal-data rejection accepted; classificazione non verificata: operation={}, field={}, scenario={}",
                operation, field.property(), sample.scenario());
    }

    private enum Channel { BFF, M2M }
}

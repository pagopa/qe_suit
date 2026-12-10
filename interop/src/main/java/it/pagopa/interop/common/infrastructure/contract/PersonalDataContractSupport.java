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
import java.util.function.Consumer;

import static it.pagopa.interop.common.eservice.domain.EServicePersonalDataField.DESCRIPTION;
import static it.pagopa.interop.common.eservice.domain.EServicePersonalDataField.NAME;

/**
 * Declares a personal-data expectation for each supplied e-service name and/or description target and
 * category. Because the Interop policies plan personal-data scenarios only on declared targets, these
 * declarations also select where the mutations are sent. Each expectation checks HTTP 400, error code
 * {@code 001-0079} and, for enriched responses, the expected field and category in BFF {@code userMessage}
 * or M2M {@code errors[].detail}. Other mutations and their expectations are unchanged.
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

    /** A payload target and the e-service field it represents. */
    public record PersonalDataTarget<T>(EServicePersonalDataField field, TargetExpression<T> expression) {
    }

    public static <T> PersonalDataTarget<T> nameAt(TargetExpression<T> expression) {
        return new PersonalDataTarget<>(NAME, expression);
    }

    public static <T> PersonalDataTarget<T> descriptionAt(TargetExpression<T> expression) {
        return new PersonalDataTarget<>(DESCRIPTION, expression);
    }

    @SafeVarargs
    public static <T> HttpContractStages.PayloadStage<T> bff(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            PersonalDataTarget<T>... targets
    ) {
        return configure(stage, mapper, operation, Channel.BFF, targets);
    }

    @SafeVarargs
    public static <T> HttpContractStages.PayloadStage<T> m2m(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            PersonalDataTarget<T>... targets
    ) {
        return configure(stage, mapper, operation, Channel.M2M, targets);
    }

    private static <T> HttpContractStages.PayloadStage<T> configure(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            Channel channel, PersonalDataTarget<T>[] targets
    ) {
        for (PersonalDataTarget<T> target : targets) {
            for (PersonalDataSample sample : PersonalDataSample.values()) {
                Consumer<Response> expectation = channel == Channel.BFF
                        ? response -> assertBff(response, mapper, operation, target.field(), sample)
                        : response -> assertM2m(response, mapper, operation, target.field(), sample);
                stage.targets(sample.scenario(), expectation, List.of(target.expression()));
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

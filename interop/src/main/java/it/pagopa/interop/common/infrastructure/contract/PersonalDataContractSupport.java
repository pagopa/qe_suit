package it.pagopa.interop.common.infrastructure.contract;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.HttpContractStages;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.PersonalDataSample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Allows personal-data mutations on e-service name/description targets and verifies their rejection.
 * BFF responses are checked against the Italian copy only: callers must send {@code Accept-Language: it}.
 */
public final class PersonalDataContractSupport {
    private static final Logger LOG = LoggerFactory.getLogger(PersonalDataContractSupport.class);
    private static final String PERSONAL_DATA_ERROR = "001-0079";
    private static final String BFF_PREFIX = "Non puoi inserire ";
    private static final String BFF_SUFFIX = ". Modifica il testo e riprova.";

    // Replace these placeholders with the actual generic copies observed at execution time.
    static final String BFF_GENERIC = "__TODO_BFF_GENERIC_PERSONAL_DATA_IT__";
    static final String M2M_GENERIC = "__TODO_M2M_GENERIC_PERSONAL_DATA_DETAIL__";

    private static final Map<PersonalDataSample, String> BFF_CATEGORY_LABELS = Map.of(
            PersonalDataSample.EMAIL_ADDRESS, "un indirizzo email",
            PersonalDataSample.IT_FISCAL_CODE, "un codice fiscale",
            PersonalDataSample.IT_VAT_CODE, "una partita IVA",
            PersonalDataSample.IT_IBAN_CODE, "un codice IBAN",
            PersonalDataSample.CREDIT_CARD, "un numero di carta di credito",
            PersonalDataSample.IT_PHONE_NUMBER, "un numero di telefono",
            PersonalDataSample.IT_CIE, "un numero di carta d\u2019identit\u00e0 elettronica",
            PersonalDataSample.IT_DRIVER_LICENSE, "un numero di patente di guida"
    );

    private PersonalDataContractSupport() {
    }

    public static <T> HttpContractStages.PayloadStage<T> bffBoth(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name, TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.BFF, Map.of(Field.NAME, name, Field.DESCRIPTION, description));
    }

    public static <T> HttpContractStages.PayloadStage<T> bffName(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name
    ) {
        return configure(stage, mapper, operation, Channel.BFF, Map.of(Field.NAME, name));
    }

    public static <T> HttpContractStages.PayloadStage<T> bffDescription(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.BFF, Map.of(Field.DESCRIPTION, description));
    }

    public static <T> HttpContractStages.PayloadStage<T> m2mBoth(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name, TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.M2M, Map.of(Field.NAME, name, Field.DESCRIPTION, description));
    }

    public static <T> HttpContractStages.PayloadStage<T> m2mName(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> name
    ) {
        return configure(stage, mapper, operation, Channel.M2M, Map.of(Field.NAME, name));
    }

    public static <T> HttpContractStages.PayloadStage<T> m2mDescription(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            TargetExpression<T> description
    ) {
        return configure(stage, mapper, operation, Channel.M2M, Map.of(Field.DESCRIPTION, description));
    }

    private static <T> HttpContractStages.PayloadStage<T> configure(
            HttpContractStages.PayloadStage<T> stage, ObjectMapper mapper, String operation,
            Channel channel, Map<Field, TargetExpression<T>> targets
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

    public static void assertBff(Response response, ObjectMapper mapper, String operation, Field field,
                                 PersonalDataSample sample) {
        JsonNode problem = personalDataProblem(response, mapper);
        JsonNode messageNode = problem.path("userMessage");
        if (!messageNode.isTextual() || messageNode.textValue().isBlank()) {
            throw new AssertionError("BFF personal-data Problem must contain a userMessage");
        }
        String message = messageNode.textValue();
        if (matchesBffMessage(message, field, sample)) {
            return;
        }
        if (message.equals(BFF_GENERIC)) {
            classificationNotVerified(operation, field, sample);
            return;
        }
        throw new AssertionError("Unexpected BFF personal-data message for field " + field.id
                + " and scenario " + sample.scenario());
    }

    public static void assertM2m(Response response, ObjectMapper mapper, String operation, Field field,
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
        throw new AssertionError("Unexpected M2M personal-data detail for field " + field.id
                + " and scenario " + sample.scenario());
    }

    private static JsonNode personalDataProblem(Response response, ObjectMapper mapper) {
        if (response.getStatusCode() != 400) {
            throw new AssertionError("Expected HTTP 400 for personal-data rejection, got " + response.getStatusCode());
        }
        final JsonNode problem;
        try {
            problem = mapper.readTree(response.asString());
        } catch (JsonProcessingException e) {
            throw new AssertionError("Personal-data Problem is not valid JSON", e);
        }
        if (problem == null || !problem.isObject()
                || !problem.path("type").isTextual() || !"about:blank".equals(problem.path("type").textValue())
                || !problem.path("status").isIntegralNumber() || problem.path("status").intValue() != 400
                || !problem.path("title").isTextual() || problem.path("title").textValue().isBlank()
                || !problem.path("errors").isArray() || problem.path("errors").isEmpty()) {
            throw new AssertionError("Malformed personal-data Problem");
        }
        boolean found = false;
        for (JsonNode error : problem.path("errors")) {
            if (!error.isObject() || !error.path("code").isTextual() || error.path("code").textValue().isBlank()
                    || !error.path("detail").isTextual() || error.path("detail").textValue().isBlank()) {
                throw new AssertionError("Malformed ProblemError");
            }
            found |= PERSONAL_DATA_ERROR.equals(error.path("code").textValue());
        }
        if (!found) {
            throw new AssertionError("Missing personal-data error code " + PERSONAL_DATA_ERROR);
        }
        return problem;
    }

    // Each clause is "<categories> nel campo “<field>”"; clauses for different fields are separated by ';'.
    private static boolean matchesBffMessage(String message, Field field, PersonalDataSample sample) {
        if (!message.startsWith(BFF_PREFIX) || !message.endsWith(BFF_SUFFIX)) {
            return false;
        }
        String fieldMarker = " nel campo \u201c" + field.italianLabel + "\u201d";
        String category = BFF_CATEGORY_LABELS.get(sample);
        String body = message.substring(BFF_PREFIX.length(), message.length() - BFF_SUFFIX.length());
        for (String clause : body.split(";\\s*")) {
            int categoryIndex = clause.indexOf(category);
            int fieldIndex = clause.indexOf(fieldMarker);
            if (categoryIndex >= 0 && fieldIndex > categoryIndex) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesM2mDetail(String detail, Field field, PersonalDataSample sample) {
        String prefix = "The field \"" + field.id + "\" contains personal data: ";
        String suffix = ". Remove this information and retry.";
        if (!detail.startsWith(prefix) || !detail.endsWith(suffix)) {
            return false;
        }
        String categories = detail.substring(prefix.length(), detail.length() - suffix.length());
        return List.of(categories.split(", ", -1)).contains(sample.name());
    }

    private static void classificationNotVerified(String operation, Field field, PersonalDataSample sample) {
        LOG.warn("Personal-data rejection accepted; classificazione non verificata: operation={}, field={}, scenario={}",
                operation, field.id, sample.scenario());
    }

    public enum Field {
        NAME("name", "Nome dell\u2019e-service"),
        DESCRIPTION("description", "Descrizione dell\u2019e-service");

        private final String id;
        private final String italianLabel;

        Field(String id, String italianLabel) {
            this.id = id;
            this.italianLabel = italianLabel;
        }
    }

    private enum Channel { BFF, M2M }
}

package it.pagopa.interop.common.infrastructure.contract;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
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

/**
 * Expectations for personal-data rejections, to be declared with {@code .targets(...)} for each category
 * and e-service field. Because the Interop policies plan personal-data scenarios only on declared targets,
 * those declarations also select where the mutations are sent. Each expectation checks HTTP 400, error code
 * {@code 001-0079} and, for enriched responses, the expected field and category in BFF {@code userMessage}
 * or M2M {@code errors[].detail}.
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

    public static Consumer<Response> bffRejectsPersonalData(
            ObjectMapper mapper, String operation, EServicePersonalDataField field, PersonalDataSample sample) {
        return response -> assertBff(response, mapper, operation, field, sample);
    }

    public static Consumer<Response> m2mRejectsPersonalData(
            ObjectMapper mapper, String operation, EServicePersonalDataField field, PersonalDataSample sample) {
        return response -> assertM2m(response, mapper, operation, field, sample);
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
        String suffix = ". Edit the text and try again.";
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
}

package it.pagopa.interop.common.eservice.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Keeps the rejection checks consistent across Cucumber and contract tests:
 * HTTP 400, a valid Problem body, and code {@code 001-0079}.
 * Channel-specific assertions verify the reported field and category separately.
 */
public final class PersonalDataProblem {
    private PersonalDataProblem() {}

    public static JsonNode require(ObjectMapper mapper, int status, String body) {
        if (status != 400) {
            throw new AssertionError("Expected HTTP 400 for personal-data rejection, got " + status);
        }
        final JsonNode problem;
        try {
            problem = mapper.readTree(body);
        } catch (JsonProcessingException e) {
            // Parser exceptions can include the response body.
            throw new AssertionError("Personal-data Problem is not valid JSON");
        }
        if (problem == null || !problem.isObject()
                || !"about:blank".equals(problem.path("type").textValue())
                || !problem.path("status").isIntegralNumber() || problem.path("status").intValue() != 400
                || !nonBlankText(problem.path("title"))
                || !problem.path("errors").isArray() || problem.path("errors").isEmpty()) {
            throw new AssertionError("Malformed personal-data Problem");
        }
        boolean found = false;
        for (JsonNode error : problem.path("errors")) {
            if (!error.isObject() || !nonBlankText(error.path("code")) || !nonBlankText(error.path("detail"))) {
                throw new AssertionError("Malformed ProblemError");
            }
            found |= "001-0079".equals(error.path("code").textValue());
        }
        if (!found) {
            throw new AssertionError("Missing personal-data error code 001-0079");
        }
        return problem;
    }

    private static boolean nonBlankText(JsonNode value) {
        return value.isTextual() && !value.textValue().isBlank();
    }
}

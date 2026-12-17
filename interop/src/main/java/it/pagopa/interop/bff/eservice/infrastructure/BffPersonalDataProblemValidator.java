package it.pagopa.interop.bff.eservice.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataCategory;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.eservice.infrastructure.PersonalDataProblem;
import it.pagopa.interop.common.eservice.infrastructure.PersonalDataUserMessage;

public final class BffPersonalDataProblemValidator {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private BffPersonalDataProblemValidator() {}

    static void assertClassified(ApiResponse response, EServicePersonalDataField field,
                                 EServicePersonalDataCategory category) {
        var problem = PersonalDataProblem.require(MAPPER, response.getStatusCode(), response.getRawContent());
        if (!PersonalDataUserMessage.matches(problem.path("userMessage").textValue(), field, category)) {
            throw new AssertionError("Expected classified personal-data rejection for " + field.property()
                    + " and " + category);
        }
    }
}

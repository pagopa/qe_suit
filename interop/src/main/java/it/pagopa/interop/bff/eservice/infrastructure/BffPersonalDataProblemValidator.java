package it.pagopa.interop.bff.eservice.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataCategory;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.eservice.infrastructure.PersonalDataProblem;

import java.util.Arrays;

public final class BffPersonalDataProblemValidator {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String PREFIX = "Non puoi inserire ";
    private static final String SUFFIX = ". Modifica il testo e riprova.";

    private BffPersonalDataProblemValidator() {}

    static void assertClassified(ApiResponse response, EServicePersonalDataField field,
                                 EServicePersonalDataCategory category) {
        var problem = PersonalDataProblem.require(MAPPER, response.getStatusCode(), response.getRawContent());
        if (!matches(problem.path("userMessage").textValue(), field, category)) {
            throw new AssertionError("Expected classified personal-data rejection for " + field.property()
                    + " and " + category);
        }
    }

    public static boolean matches(String message, EServicePersonalDataField field,
                                  EServicePersonalDataCategory category) {
        if (message == null || !message.startsWith(PREFIX) || !message.endsWith(SUFFIX)) {
            return false;
        }
        String label = switch (category) {
            case EMAIL_ADDRESS -> "un indirizzo email";
            case IT_FISCAL_CODE -> "un codice fiscale";
            case IT_VAT_CODE -> "una partita IVA";
            case IT_IBAN_CODE -> "un codice IBAN";
            case CREDIT_CARD -> "un numero di carta di credito";
            case IT_PHONE_NUMBER -> "un numero di telefono";
            case IT_CIE -> "un numero di carta d\u2019identit\u00e0 elettronica";
            case IT_DRIVER_LICENSE -> "un numero di patente di guida";
        };
        String fieldLabel = field == EServicePersonalDataField.NAME ? "Nome" : "Descrizione";
        String marker = " nel campo \u201c" + fieldLabel + " dell\u2019e-service\u201d";
        String body = message.substring(PREFIX.length(), message.length() - SUFFIX.length());
        for (String clause : body.split(";\\s*")) {
            if (clause.endsWith(marker)) {
                String labels = clause.substring(0, clause.length() - marker.length());
                if (Arrays.asList(labels.split(",\\s+| e ")).contains(label)) {
                    return true;
                }
            }
        }
        return false;
    }
}

package it.pagopa.interop.common.eservice.infrastructure.cucumber;

import io.cucumber.java.ParameterType;
import it.pagopa.interop.common.eservice.domain.EServiceMode;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataCategory;
import it.pagopa.interop.common.eservice.domain.EServicePersonalDataField;
import it.pagopa.interop.common.eservice.domain.GracePeriodDays;
import it.pagopa.interop.common.eservice.domain.SoapInterfaceUploadFailureReason;

import java.util.Arrays;
import java.util.Locale;

public class EServiceParameterTypes {

    @ParameterType("IT_FISCAL_CODE|EMAIL_ADDRESS|IT_IBAN_CODE|IT_VAT_CODE|CREDIT_CARD|IT_PHONE_NUMBER|IT_CIE|IT_DRIVER_LICENSE")
    public EServicePersonalDataCategory personalDataCategory(String value) {
        return EServicePersonalDataCategory.valueOf(value);
    }

    @ParameterType("name|description")
    public EServicePersonalDataField personalDataField(String value) {
        return EServicePersonalDataField.valueOf(value.toUpperCase(Locale.ROOT));
    }

    @ParameterType("30|60|90|120")
    public GracePeriodDays gracePeriodDays(String value) {
        int days = Integer.parseInt(value);
        return Arrays.stream(GracePeriodDays.values())
                .filter(period -> period.getDays() == days)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported grace period in days: " + value));
    }

    @ParameterType("assenza di soap:address|file SOAP non parsabile|assenza di soap:operation")
    public SoapInterfaceUploadFailureReason soapInterfaceUploadFailureReason(String reason) {
        return switch (reason) {
            case "assenza di soap:address" -> SoapInterfaceUploadFailureReason.MISSING_SOAP_ADDRESS;
            case "file SOAP non parsabile" -> SoapInterfaceUploadFailureReason.NOT_PARSABLE_SOAP_FILE;
            case "assenza di soap:operation" -> SoapInterfaceUploadFailureReason.MISSING_SOAP_OPERATION;
            default -> throw new IllegalArgumentException("Motivo di rifiuto upload interfaccia SOAP non supportato: " + reason);
        };
    }

    @ParameterType("ricezione|erogazione")
    public EServiceMode eServiceMode(String mode) {
        return switch (mode.toLowerCase()) {
            case "ricezione" -> EServiceMode.RECEIVE;
            case "erogazione" -> EServiceMode.DELIVER;
            default -> throw new IllegalArgumentException("Modalità e-service non supportata: " + mode);
        };
    }
}

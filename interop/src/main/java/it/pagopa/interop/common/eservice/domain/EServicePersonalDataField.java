package it.pagopa.interop.common.eservice.domain;

/**
 * Identifies the field under test. The same rejection code applies to both fields,
 * so the enriched error message must identify which field the user should correct.
 */
public enum EServicePersonalDataField {
    NAME("name"), DESCRIPTION("description");

    private final String property;

    EServicePersonalDataField(String property) {
        this.property = property;
    }

    public String property() {
        return property;
    }
}

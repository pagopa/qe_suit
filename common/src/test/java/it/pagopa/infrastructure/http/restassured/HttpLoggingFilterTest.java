package it.pagopa.infrastructure.http.restassured;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HttpLoggingFilterTest {

    @Test
    void headerValue_masksAuthenticationHeadersWhateverTheCase() {
        assertEquals(HttpLoggingFilter.MASK, HttpLoggingFilter.headerValue("Authorization", "Bearer abc"));
        assertEquals(HttpLoggingFilter.MASK, HttpLoggingFilter.headerValue("X-API-KEY", "key"));
        assertEquals(HttpLoggingFilter.MASK, HttpLoggingFilter.headerValue("Cookie", "a=b"));
    }

    @Test
    void headerValue_keepsOtherHeaders() {
        assertEquals("application/json", HttpLoggingFilter.headerValue("Content-Type", "application/json"));
    }

    @Test
    void responseBody_omitsOnlySuccessBodiesWhenRequested() {
        assertEquals("<omesso: 4 caratteri>", HttpLoggingFilter.responseBody(200, "[{}]", true));
        assertEquals("{\"code\":\"X\"}", HttpLoggingFilter.responseBody(400, "{\"code\":\"X\"}", true));
        assertEquals("[{}]", HttpLoggingFilter.responseBody(200, "[{}]", false));
    }
}

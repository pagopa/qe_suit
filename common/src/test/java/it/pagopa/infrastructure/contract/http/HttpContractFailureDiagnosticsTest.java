package it.pagopa.infrastructure.contract.http;

import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HttpContractFailureDiagnosticsTest {

    @Test
    void responseBody_omitsSuccessBody() {
        assertEquals("<omesso: 11 caratteri>", HttpContractFailureDiagnostics.responseBody(response(200, "[{\"iun\":1}]")));
    }

    @Test
    void responseBody_keepsErrorBody() {
        assertEquals("{\"code\":\"X\"}", HttpContractFailureDiagnostics.responseBody(response(400, "{\"code\":\"X\"}")));
    }

    @Test
    void responseBody_keepsEmptySuccessBody() {
        assertEquals("", HttpContractFailureDiagnostics.responseBody(response(204, "")));
    }

    private static Response response(int status, String body) {
        Response response = mock(Response.class);
        when(response.getStatusCode()).thenReturn(status);
        when(response.asString()).thenReturn(body);
        return response;
    }
}

package it.pagopa.infrastructure.http.restassured;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HttpLoggingFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        logRequest(requestSpec);

        Response originalResponse = ctx.next(requestSpec, responseSpec);

        // Salva il body SUBITO DOPO aver ricevuto la response
        // Prima che altri filtri (come OpenApiValidationFilter) lo consumino o lancino eccezioni
        String cachedBody = null;
        try {
            cachedBody = originalResponse.asString();
        } catch (Exception e) {
            log.warn("Could not cache response body", e);
        }

        // Prova a loggare con il body salvato
        try {
            logResponseWithCachedBody(originalResponse, cachedBody);
        } catch (Exception e) {
            log.warn("Could not log response", e);
        }

        return originalResponse;
    }

    private void logRequest(FilterableRequestSpecification requestSpec) {
        log.info("Request Method: {}", requestSpec.getMethod());
        log.info("Request URI: {}", requestSpec.getURI());

        // Logs header request
        requestSpec.getHeaders().forEach(header ->
                log.info("Request Header: {} = {}", header.getName(), header.getValue())
        );

        // Logs request body
        if (requestSpec.getBody() != null) {
            log.info("Request Body: {}", requestSpec.getBody().toString());
        }
    }

    private void logResponseWithCachedBody(Response response, String cachedBody) {
        log.info("Response Status Code: {}", response.getStatusCode());

        // Estrae il testo dello status (es: "OK" da "HTTP/1.1 200 OK")
        String statusLine = response.getStatusLine();
        String statusCodeStr = String.valueOf(response.getStatusCode());
        String statusText = statusLine.substring(statusLine.indexOf(statusCodeStr) + statusCodeStr.length()).trim();
        log.info("Response Status Text: {}", statusText);

        // Logs header response
        response.getHeaders().forEach(header ->
                log.info("Response Header: {} = {}", header.getName(), header.getValue())
        );

        // Logs response body (usando il body cachato PRIMA che altri filtri lo consumino)
        if (cachedBody != null && !cachedBody.isBlank()) {
            log.info("Response Body: {}", cachedBody);
        }
    }
}

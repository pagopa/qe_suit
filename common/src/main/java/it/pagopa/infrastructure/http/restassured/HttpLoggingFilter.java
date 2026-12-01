package it.pagopa.infrastructure.http.restassured;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import lombok.extern.slf4j.Slf4j;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Scrive nei log richiesta e risposta HTTP.
 * <p>
 * Gli header di autenticazione ({@link #SENSITIVE_HEADERS}) sono sempre mascherati. Il body di una
 * risposta riuscita si puo' omettere per le richieste che restituiscono dati personali (per esempio
 * gli eventi delle notifiche): resta la sua lunghezza, mentre il body delle risposte di errore resta
 * nei log, perche' serve a diagnosticare i fallimenti.
 */
@Slf4j
public class HttpLoggingFilter implements Filter {

    static final String MASK = "***";

    static final Set<String> SENSITIVE_HEADERS = Set.of("authorization", "x-api-key", "cookie", "set-cookie");

    private final Predicate<FilterableRequestSpecification> omitSuccessBody;

    public HttpLoggingFilter() {
        this(request -> false);
    }

    /**
     * @param omitSuccessBody vero per le richieste di cui non scrivere il body di una risposta 2xx
     */
    public HttpLoggingFilter(Predicate<FilterableRequestSpecification> omitSuccessBody) {
        this.omitSuccessBody = Objects.requireNonNull(omitSuccessBody, "omitSuccessBody must not be null");
    }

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
            logResponseWithCachedBody(originalResponse, cachedBody, omitSuccessBody.test(requestSpec));
        } catch (Exception e) {
            log.warn("Could not log response", e);
        }

        return originalResponse;
    }

    static String headerValue(String name, String value) {
        return name != null && SENSITIVE_HEADERS.contains(name.toLowerCase(Locale.ROOT)) ? MASK : value;
    }

    static String responseBody(int statusCode, String body, boolean omitSuccessBody) {
        if (body == null) {
            return "";
        }
        boolean success = statusCode >= 200 && statusCode < 300;
        return omitSuccessBody && success ? "<omesso: " + body.length() + " caratteri>" : body;
    }

    private void logRequest(FilterableRequestSpecification requestSpec) {
        log.info("Request Method: {}", requestSpec.getMethod());
        log.info("Request URI: {}", requestSpec.getURI());

        // Logs header request
        requestSpec.getHeaders().forEach(header ->
                log.info("Request Header: {} = {}", header.getName(), headerValue(header.getName(), header.getValue()))
        );

        // Logs request body
        if (requestSpec.getBody() != null) {
            log.info("Request Body: {}", requestSpec.getBody().toString());
        }
    }

    private void logResponseWithCachedBody(Response response, String cachedBody, boolean omitSuccessBody) {
        log.info("Response Status Code: {}", response.getStatusCode());

        // Estrae il testo dello status (es: "OK" da "HTTP/1.1 200 OK")
        String statusLine = response.getStatusLine();
        String statusCodeStr = String.valueOf(response.getStatusCode());
        String statusText = statusLine.substring(statusLine.indexOf(statusCodeStr) + statusCodeStr.length()).trim();
        log.info("Response Status Text: {}", statusText);

        // Logs header response
        response.getHeaders().forEach(header ->
                log.info("Response Header: {} = {}", header.getName(), headerValue(header.getName(), header.getValue()))
        );

        // Logs response body (usando il body cachato PRIMA che altri filtri lo consumino)
        if (cachedBody != null && !cachedBody.isBlank()) {
            log.info("Response Body: {}", responseBody(response.getStatusCode(), cachedBody, omitSuccessBody));
        }
    }
}

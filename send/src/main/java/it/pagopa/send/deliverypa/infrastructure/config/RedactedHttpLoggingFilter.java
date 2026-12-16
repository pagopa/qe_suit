package it.pagopa.send.deliverypa.infrastructure.config;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Log minimale delle chiamate verso delivery: niente header (x-api-key) e niente body
 * (le risposte di preload contengono secret e url di upload).
 */
public class RedactedHttpLoggingFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(RedactedHttpLoggingFilter.class);

    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification response,
            FilterContext ctx
    ) {
        Response result = ctx.next(request, response);
        LOG.info("{} {} -> {}", request.getMethod(), request.getURI(), result.getStatusCode());
        return result;
    }
}
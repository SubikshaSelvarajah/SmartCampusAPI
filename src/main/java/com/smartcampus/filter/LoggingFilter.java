package com.smartcampus.filter;

import javax.ws.rs.container.*;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Part 5.5 - API Request & Response Logging Filter
 *
 * Implements BOTH ContainerRequestFilter and ContainerResponseFilter
 * so we log every incoming request and every outgoing response.
 *
 * Why use filters instead of Logger.info() in every method?
 * - Filters are a "cross-cutting concern" — logic that applies to ALL
 *   endpoints without modifying any of them.
 * - Adding logging to each resource method violates DRY (Don't Repeat Yourself).
 * - Filters are registered once and run automatically for every request.
 * - Easy to enable/disable globally without touching business logic.
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    /**
     * Runs BEFORE the request reaches the resource method.
     * Logs the HTTP method and full request URI.
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info(String.format(
            "[REQUEST]  Method: %-7s | URI: %s",
            requestContext.getMethod(),
            requestContext.getUriInfo().getRequestUri()
        ));
    }

    /**
     * Runs AFTER the resource method returns a response.
     * Logs the HTTP status code sent back to the client.
     */
    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        LOGGER.info(String.format(
            "[RESPONSE] Method: %-7s | URI: %s | Status: %d %s",
            requestContext.getMethod(),
            requestContext.getUriInfo().getRequestUri(),
            responseContext.getStatus(),
            responseContext.getStatusInfo().getReasonPhrase()
        ));
    }
}

package com.smartcampus.exception;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles all built-in JAX-RS exceptions (NotFoundException, BadRequestException, etc.)
 * BEFORE the GlobalExceptionMapper catches them as Throwable.
 *
 * Without this, throwing NotFoundException in the sub-resource locator gets
 * swallowed by GlobalExceptionMapper and wrongly returns 500.
 * With this mapper, it correctly returns 404 with a clean JSON body.
 */
@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException exception) {
        int status = exception.getResponse().getStatus();

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("status", "error");
        error.put("httpCode", status);
        error.put("error", Response.Status.fromStatusCode(status) != null
                ? Response.Status.fromStatusCode(status).getReasonPhrase()
                : "Error");
        error.put("message", exception.getMessage() != null
                ? exception.getMessage()
                : "Resource not found.");

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}

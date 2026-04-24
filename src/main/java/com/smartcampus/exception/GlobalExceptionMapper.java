package com.smartcampus.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Part 5.4 - Global Safety Net: catches ALL unhandled Throwables.
 *
 * Security Reason: Java stack traces expose:
 * - Internal class names and file paths (reveals project structure)
 * - Library names and versions (attacker knows which CVEs apply)
 * - Business logic flow (attacker can infer how the system works)
 * - Database queries / SQL (in DB-backed apps)
 *
 * This mapper intercepts everything and returns a safe, generic 500
 * with no internal details. The real error is logged server-side only.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        // Log the full error server-side (visible in server logs, not to client)
        LOGGER.log(Level.SEVERE, "Unhandled exception caught by global mapper: ", exception);

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("status", "error");
        error.put("httpCode", 500);
        error.put("error", "Internal Server Error");
        error.put("message", "An unexpected error occurred. Please contact the API administrator.");

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}

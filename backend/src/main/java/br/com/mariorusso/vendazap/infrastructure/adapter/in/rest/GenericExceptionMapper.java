package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.time.Instant;

/**
 * Prevents internal stack traces or implementation details from leaking in 500 responses.
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GenericExceptionMapper.class);

    @Override
    public Response toResponse(Throwable ex) {
        if (ex instanceof WebApplicationException wae) {
            int status = wae.getResponse() != null ? wae.getResponse().getStatus() : 500;
            String code = switch (status) {
                case 400 -> "BAD_REQUEST";
                case 401 -> "UNAUTHORIZED";
                case 403 -> "FORBIDDEN";
                case 404 -> "NOT_FOUND";
                case 405 -> "METHOD_NOT_ALLOWED";
                case 413 -> "PAYLOAD_TOO_LARGE";
                case 415 -> "UNSUPPORTED_MEDIA_TYPE";
                default -> "HTTP_ERROR";
            };
            String msg = status >= 500 ? "Erro interno no servidor." : wae.getMessage();
            return Response.status(status)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new RestDtos.ApiErrorResponse(code, msg, status, Instant.now()))
                    .build();
        }

        LOG.error("Unhandled internal server error", ex);
        RestDtos.ApiErrorResponse body = new RestDtos.ApiErrorResponse(
                "INTERNAL_ERROR",
                "Erro interno no servidor.",
                500,
                Instant.now()
        );
        return Response.status(500)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}

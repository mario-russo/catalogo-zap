package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.exception.ConflictException;
import br.com.mariorusso.vendazap.domain.exception.DomainException;
import br.com.mariorusso.vendazap.domain.exception.ForbiddenOperationException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.exception.UnauthorizedException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.Instant;

@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {

    @Override
    public Response toResponse(DomainException ex) {
        int status = switch (ex) {
            case InvalidDomainValueException ignored -> 400;
            case UnauthorizedException ignored -> 401;
            case ForbiddenOperationException ignored -> 403;
            case ResourceNotFoundException ignored -> 404;
            case ConflictException ignored -> 409;
            case BusinessRuleException ignored -> 422;
            default -> 400;
        };

        RestDtos.ApiErrorResponse body = new RestDtos.ApiErrorResponse(
                ex.getErrorCode(),
                ex.getMessage(),
                status,
                Instant.now()
        );

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}

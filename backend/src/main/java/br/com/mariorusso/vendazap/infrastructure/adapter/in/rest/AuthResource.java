package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.port.in.AuthUseCase;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
public class AuthResource {

    @Inject
    AuthUseCase authUseCase;

    @POST
    @Path("/register")
    public Response register(@Valid RestDtos.RegisterRequest request) {
        AuthUseCase.AuthResult result = authUseCase.register(new AuthUseCase.RegisterCommand(
                request.ownerName(),
                request.email(),
                request.password(),
                request.storeName(),
                request.storeSlug(),
                request.whatsapp()
        ));
        return Response.status(Response.Status.CREATED)
                .entity(RestDtos.AuthResponse.from(result))
                .build();
    }

    @POST
    @Path("/login")
    public RestDtos.AuthResponse login(@Valid RestDtos.LoginRequest request) {
        AuthUseCase.AuthResult result = authUseCase.login(new AuthUseCase.LoginCommand(
                request.email(),
                request.password()
        ));
        return RestDtos.AuthResponse.from(result);
    }
}

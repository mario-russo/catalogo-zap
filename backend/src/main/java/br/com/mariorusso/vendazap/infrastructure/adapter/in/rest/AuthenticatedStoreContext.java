package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.exception.UnauthorizedException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.UUID;

@RequestScoped
public class AuthenticatedStoreContext {

    @Inject
    JsonWebToken jwt;

    public UUID currentStoreId() {
        Object claim = jwt.getClaim("storeId");
        if (claim == null) {
            throw new UnauthorizedException("Token inválido ou sem identificação da loja.");
        }
        try {
            return UUID.fromString(claim.toString());
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Identificador da loja no token é inválido.");
        }
    }
}

package br.com.mariorusso.vendazap.domain.exception;

public final class UnauthorizedException extends DomainException {

    public UnauthorizedException(String message) {
        super("UNAUTHORIZED", message);
    }
}

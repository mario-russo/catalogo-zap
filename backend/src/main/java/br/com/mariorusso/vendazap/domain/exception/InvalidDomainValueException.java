package br.com.mariorusso.vendazap.domain.exception;

public final class InvalidDomainValueException extends DomainException {

    public InvalidDomainValueException(String message) {
        super("INVALID_VALUE", message);
    }
}

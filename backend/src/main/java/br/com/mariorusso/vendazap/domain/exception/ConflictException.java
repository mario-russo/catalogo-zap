package br.com.mariorusso.vendazap.domain.exception;

public final class ConflictException extends DomainException {

    public ConflictException(String errorCode, String message) {
        super(errorCode, message);
    }
}

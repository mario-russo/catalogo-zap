package br.com.mariorusso.vendazap.domain.exception;

public final class BusinessRuleException extends DomainException {

    public BusinessRuleException(String errorCode, String message) {
        super(errorCode, message);
    }
}

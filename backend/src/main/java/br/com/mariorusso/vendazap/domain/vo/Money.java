package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

import java.text.NumberFormat;
import java.util.Locale;

public record Money(long cents) implements Comparable<Money> {

    private static final Locale PT_BR = Locale.of("pt", "BR");

    public Money {
        if (cents < 0) {
            throw new InvalidDomainValueException("Valor monetário não pode ser negativo.");
        }
    }

    public static Money zero() {
        return new Money(0L);
    }

    public static Money ofCents(long cents) {
        return new Money(cents);
    }

    public Money add(Money other) {
        if (other == null) {
            throw new InvalidDomainValueException("Valor para soma não pode ser nulo.");
        }
        return new Money(Math.addExact(this.cents, other.cents));
    }

    public Money multiply(int quantity) {
        if (quantity < 0) {
            throw new InvalidDomainValueException("Quantidade não pode ser negativa.");
        }
        return new Money(Math.multiplyExact(this.cents, quantity));
    }

    public boolean isZero() {
        return cents == 0L;
    }

    public boolean isPositive() {
        return cents > 0L;
    }

    public String formatBrl() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(PT_BR);
        return nf.format(cents / 100.0);
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(this.cents, other.cents);
    }
}

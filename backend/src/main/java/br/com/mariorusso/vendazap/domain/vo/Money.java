package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

public record Money(long cents) implements Comparable<Money> {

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

    /**
     * Pure, locale-independent BRL formatter (Native Image friendly: zero ICU/NumberFormat overhead).
     */
    public String formatBrl() {
        long reais = cents / 100;
        long centavos = cents % 100;

        String rawReais = Long.toString(reais);
        StringBuilder formatted = new StringBuilder(rawReais.length() + 8);
        formatted.append("R$ ");
        int len = rawReais.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) {
                formatted.append('.');
            }
            formatted.append(rawReais.charAt(i));
        }
        formatted.append(',');
        if (centavos < 10) {
            formatted.append('0');
        }
        formatted.append(centavos);
        return formatted.toString();
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(this.cents, other.cents);
    }
}

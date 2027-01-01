package br.com.mariorusso.vendazap.domain.vo;

public enum BillingCycle {
    MONTHLY(30, Money.ofCents(5999), "Mensal"),
    ANNUAL(365, Money.ofCents(59999), "Anual");

    private final int days;
    private final Money price;
    private final String label;

    BillingCycle(int days, Money price, String label) {
        this.days = days;
        this.price = price;
        this.label = label;
    }

    public int days() {
        return days;
    }

    public Money price() {
        return price;
    }

    public String label() {
        return label;
    }
}

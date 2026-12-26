package br.com.mariorusso.vendazap.domain.vo;

public enum OrderStatus {
    NEW,
    CONFIRMED,
    DELIVERED,
    CANCELED;

    public boolean canTransitionTo(OrderStatus target) {
        if (target == null || target == this) {
            return false;
        }
        return switch (this) {
            case NEW -> target == CONFIRMED || target == DELIVERED || target == CANCELED;
            case CONFIRMED -> target == DELIVERED || target == CANCELED;
            case DELIVERED, CANCELED -> false;
        };
    }

    public boolean countsAsRevenue() {
        return this != CANCELED;
    }
}

package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.vo.Money;

public record DashboardMetrics(
        long ordersToday,
        long ordersThisMonth,
        Money revenueToday,
        Money revenueThisMonth,
        long activeProductsCount,
        long totalProductsCount
) {
    public Money averageTicketThisMonth() {
        if (ordersThisMonth <= 0) {
            return Money.zero();
        }
        return Money.ofCents(revenueThisMonth.cents() / ordersThisMonth);
    }
}

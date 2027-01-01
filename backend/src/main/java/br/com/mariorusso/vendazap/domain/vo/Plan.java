package br.com.mariorusso.vendazap.domain.vo;

public enum Plan {
    FREE(10, true, false),
    PRO(Integer.MAX_VALUE, false, true);

    private final int maxProducts;
    private final boolean showsWatermark;
    private final boolean allowsDashboard;

    Plan(int maxProducts, boolean showsWatermark, boolean allowsDashboard) {
        this.maxProducts = maxProducts;
        this.showsWatermark = showsWatermark;
        this.allowsDashboard = allowsDashboard;
    }

    public int maxProducts() {
        return maxProducts;
    }

    public boolean allowsAdditionalProduct(long currentProductCount) {
        return currentProductCount < maxProducts;
    }

    public boolean showsWatermark() {
        return showsWatermark;
    }

    public boolean allowsDashboard() {
        return allowsDashboard;
    }
}

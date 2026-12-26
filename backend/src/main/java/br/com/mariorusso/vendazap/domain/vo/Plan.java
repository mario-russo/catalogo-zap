package br.com.mariorusso.vendazap.domain.vo;

public enum Plan {
    FREE(15, true),
    PRO(Integer.MAX_VALUE, false);

    private final int maxProducts;
    private final boolean showsWatermark;

    Plan(int maxProducts, boolean showsWatermark) {
        this.maxProducts = maxProducts;
        this.showsWatermark = showsWatermark;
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
}

package strategy;

public class PercentageDiscount implements DiscountStrategy {

    private final double percent;

    public PercentageDiscount(double percent) {
        if (!Double.isFinite(percent) || percent <= 0 || percent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100 percent.");
        }

        this.percent = percent;
    }

    public double getPercent() {
        return percent;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return subtotal * percent / 100;
    }
}

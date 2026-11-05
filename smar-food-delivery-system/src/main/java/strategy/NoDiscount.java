package strategy;

public class NoDiscount implements DiscountStrategy {

    @Override
    public double calculateDiscount(double subtotal) {
        return 0;
    }
}

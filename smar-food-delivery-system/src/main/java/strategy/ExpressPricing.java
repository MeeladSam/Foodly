package strategy;

public class ExpressPricing implements PricingStrategy {

    public static final double EXTRA_FEE = 10.0;

    @Override
    public String getName() {
        return "Express";
    }

    @Override
    public double adjustFee(double deliveryFee) {
        return deliveryFee + EXTRA_FEE;
    }
}

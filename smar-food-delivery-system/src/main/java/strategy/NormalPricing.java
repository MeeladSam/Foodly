package strategy;

public class NormalPricing implements PricingStrategy {

    @Override
    public String getName() {
        return "Normal";
    }

    @Override
    public double adjustFee(double deliveryFee) {
        return deliveryFee;
    }
}

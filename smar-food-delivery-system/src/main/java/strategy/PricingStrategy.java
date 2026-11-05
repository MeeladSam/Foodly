package strategy;

public interface PricingStrategy {

    String getName();

    double adjustFee(double deliveryFee);
}

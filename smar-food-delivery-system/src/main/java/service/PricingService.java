package service;

import domain.PriceQuote;
import domain.Restaurant;
import strategy.DeliveryFeeStrategy;
import strategy.DistanceDeliveryFee;

public class PricingService {

    private final DeliveryFeeStrategy deliveryFeeStrategy;

    public PricingService() {
        this(new DistanceDeliveryFee());
    }

    public PricingService(DeliveryFeeStrategy deliveryFeeStrategy) {
        this.deliveryFeeStrategy = deliveryFeeStrategy;
    }

    public PriceQuote quote(Restaurant restaurant, double deliveryX, double deliveryY,
                            double subtotal) {

        double distance = restaurant.distanceTo(deliveryX, deliveryY);
        double fee = deliveryFeeStrategy.calculateFee(distance);

        return new PriceQuote(subtotal, distance, fee);
    }
}

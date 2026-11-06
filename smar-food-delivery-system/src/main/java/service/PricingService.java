package service;

import domain.PriceQuote;
import domain.Restaurant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import strategy.DeliveryFeeStrategy;
import strategy.DiscountStrategy;
import strategy.DistanceDeliveryFee;
import strategy.ExpressPricing;
import strategy.NoDiscount;
import strategy.NormalPricing;
import strategy.PeakHourPricing;
import strategy.PercentageDiscount;
import strategy.PricingStrategy;

public class PricingService {

    private static final Map<String, DiscountStrategy> PROMO_CODES =
            Map.of("FOODLY10", new PercentageDiscount(10));

    private final DeliveryFeeStrategy deliveryFeeStrategy;
    private final TimeService timeService;

    public PricingService() {
        this(new DistanceDeliveryFee(), new SystemTimeService());
    }

    public PricingService(DeliveryFeeStrategy deliveryFeeStrategy) {
        this(deliveryFeeStrategy, new SystemTimeService());
    }

    public PricingService(TimeService timeService) {
        this(new DistanceDeliveryFee(), timeService);
    }

    public PricingService(DeliveryFeeStrategy deliveryFeeStrategy, TimeService timeService) {
        this.deliveryFeeStrategy = deliveryFeeStrategy;
        this.timeService = timeService;
    }

    public TimeService getTimeService() {
        return timeService;
    }

    public PriceQuote quote(Restaurant restaurant, double deliveryX, double deliveryY,
                            double subtotal, boolean express, String promoCode)
            throws InvalidOrderException {

        DiscountStrategy discountStrategy = findDiscount(promoCode);

        double distance = restaurant.distanceTo(deliveryX, deliveryY);
        double fee = deliveryFeeStrategy.calculateFee(distance);

        List<String> applied = new ArrayList<>();
        for (PricingStrategy strategy : selectPricing(express)) {
            fee = strategy.adjustFee(fee);
            applied.add(strategy.getName());
        }

        double discount = Math.min(round(discountStrategy.calculateDiscount(subtotal)), subtotal);

        return new PriceQuote(subtotal, distance, round(fee), discount, express, applied);
    }

    public List<PricingStrategy> selectPricing(boolean express) {
        List<PricingStrategy> strategies = new ArrayList<>();

        if (PeakHourPricing.isPeakHour(timeService.now().toLocalTime())) {
            strategies.add(new PeakHourPricing());
        }

        if (express) {
            strategies.add(new ExpressPricing());
        }

        if (strategies.isEmpty()) {
            strategies.add(new NormalPricing());
        }

        return strategies;
    }

    public DiscountStrategy findDiscount(String promoCode) throws InvalidOrderException {
        if (promoCode == null || promoCode.isBlank()) {
            return new NoDiscount();
        }

        DiscountStrategy discount = PROMO_CODES.get(promoCode.trim().toUpperCase(Locale.ROOT));

        if (discount == null) {
            throw new InvalidOrderException("Promo code '" + promoCode.trim() + "' is not valid.");
        }

        return discount;
    }

    private static double round(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}

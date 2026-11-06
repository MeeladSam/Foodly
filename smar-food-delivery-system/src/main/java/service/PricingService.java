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

/**
 * Calculates the price of an order: the delivery fee, any extra pricing
 * (peak hour or express) and the promo code discount.
 * Each part uses a strategy so it can be changed or mocked in tests.
 */
public class PricingService {

    /** Valid promo codes and the discount each one gives. */
    private static final Map<String, DiscountStrategy> PROMO_CODES =
            Map.of("FOODLY10", new PercentageDiscount(10));

    /** Calculates the delivery fee from the distance. */
    private final DeliveryFeeStrategy deliveryFeeStrategy;

    /** Gives the current time, used to check peak hours. */
    private final TimeService timeService;

    /**
     * Creates the service with the distance based fee and the system clock.
     */
    public PricingService() {
        this(new DistanceDeliveryFee(), new SystemTimeService());
    }

    /**
     * Creates the service with a given fee strategy and the system clock.
     *
     * @param deliveryFeeStrategy the strategy used for the delivery fee
     */
    public PricingService(DeliveryFeeStrategy deliveryFeeStrategy) {
        this(deliveryFeeStrategy, new SystemTimeService());
    }

    /**
     * Creates the service with the distance based fee and a given clock.
     *
     * @param timeService the clock to use
     */
    public PricingService(TimeService timeService) {
        this(new DistanceDeliveryFee(), timeService);
    }

    /**
     * Creates the service with a given fee strategy and clock.
     *
     * @param deliveryFeeStrategy the strategy used for the delivery fee
     * @param timeService the clock to use
     */
    public PricingService(DeliveryFeeStrategy deliveryFeeStrategy, TimeService timeService) {
        this.deliveryFeeStrategy = deliveryFeeStrategy;
        this.timeService = timeService;
    }

    /**
     * Returns the clock used by this service.
     *
     * @return the time service
     */
    public TimeService getTimeService() {
        return timeService;
    }

    /**
     * Calculates the price of an order. The discount is taken from the food
     * subtotal only, not from the delivery fee.
     *
     * @param restaurant the restaurant of the order
     * @param deliveryX the x location of the delivery address
     * @param deliveryY the y location of the delivery address
     * @param subtotal the price of the food items
     * @param express true if the customer chose express delivery
     * @param promoCode the promo code, or null if there is none
     * @return the price quote with the fee, discount and total
     * @throws InvalidOrderException if the promo code is not valid
     */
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

    /**
     * Returns the pricing rules to apply to the delivery fee. Peak hour
     * pricing applies at 12:00-14:00 and 18:00-21:00, express pricing applies
     * if the customer chose it, and normal pricing is used otherwise.
     *
     * @param express true if the customer chose express delivery
     * @return the list of pricing rules
     */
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

    /**
     * Finds the discount for a promo code. Upper and lower case are treated
     * the same.
     *
     * @param promoCode the promo code, or null or empty if there is none
     * @return the discount for the code, or no discount if there is no code
     * @throws InvalidOrderException if the code does not exist
     */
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

    /**
     * Rounds an amount to two decimal places.
     *
     * @param amount the amount to round
     * @return the rounded amount
     */
    private static double round(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}

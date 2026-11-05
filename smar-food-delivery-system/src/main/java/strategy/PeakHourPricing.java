package strategy;

import java.time.LocalTime;

public class PeakHourPricing implements PricingStrategy {

    public static final double MULTIPLIER = 1.5;

    private static final LocalTime LUNCH_START = LocalTime.of(12, 0);
    private static final LocalTime LUNCH_END = LocalTime.of(14, 0);
    private static final LocalTime DINNER_START = LocalTime.of(18, 0);
    private static final LocalTime DINNER_END = LocalTime.of(21, 0);

    public static boolean isPeakHour(LocalTime time) {
        return isBetween(time, LUNCH_START, LUNCH_END)
                || isBetween(time, DINNER_START, DINNER_END);
    }

    private static boolean isBetween(LocalTime time, LocalTime start, LocalTime end) {
        return !time.isBefore(start) && time.isBefore(end);
    }

    @Override
    public String getName() {
        return "Peak hour";
    }

    @Override
    public double adjustFee(double deliveryFee) {
        return deliveryFee * MULTIPLIER;
    }
}

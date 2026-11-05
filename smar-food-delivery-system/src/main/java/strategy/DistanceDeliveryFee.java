package strategy;

public class DistanceDeliveryFee implements DeliveryFeeStrategy {

    public static final double BASE_FEE = 5.0;
    public static final double FEE_PER_KM = 1.5;

    @Override
    public double calculateFee(double distanceKm) {
        if (!Double.isFinite(distanceKm) || distanceKm < 0) {
            throw new IllegalArgumentException("Distance must be a positive number.");
        }

        return Math.round((BASE_FEE + FEE_PER_KM * distanceKm) * 100) / 100.0;
    }
}

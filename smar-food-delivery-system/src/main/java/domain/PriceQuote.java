package domain;

public class PriceQuote {

    private final double subtotal;
    private final double distanceKm;
    private final double deliveryFee;

    public PriceQuote(double subtotal, double distanceKm, double deliveryFee) {
        this.subtotal = subtotal;
        this.distanceKm = distanceKm;
        this.deliveryFee = deliveryFee;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getTotal() {
        return subtotal + deliveryFee;
    }
}

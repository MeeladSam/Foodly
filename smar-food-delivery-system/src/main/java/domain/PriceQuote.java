package domain;

import java.util.List;

public class PriceQuote {

    private final double subtotal;
    private final double distanceKm;
    private final double deliveryFee;
    private final double discount;
    private final boolean express;
    private final List<String> appliedPricing;

    public PriceQuote(double subtotal, double distanceKm, double deliveryFee,
                      double discount, boolean express, List<String> appliedPricing) {
        this.subtotal = subtotal;
        this.distanceKm = distanceKm;
        this.deliveryFee = deliveryFee;
        this.discount = discount;
        this.express = express;
        this.appliedPricing = List.copyOf(appliedPricing);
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

    public double getDiscount() {
        return discount;
    }

    public boolean isExpress() {
        return express;
    }

    public List<String> getAppliedPricing() {
        return appliedPricing;
    }

    public double getTotal() {
        return subtotal - discount + deliveryFee;
    }
}

package service;

import domain.Restaurant;
import java.util.Locale;

public class DeliveryPolicy {

    public void checkRestaurantAndAddress(Restaurant restaurant, String deliveryAddress,
                                          double deliveryX, double deliveryY)
            throws InvalidOrderException {

        if (!restaurant.isOpen()) {
            throw new InvalidOrderException(restaurant.getName() + " is closed.");
        }

        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new InvalidOrderException("Delivery address is required.");
        }

        if (!Double.isFinite(deliveryX) || !Double.isFinite(deliveryY)) {
            throw new InvalidOrderException("Delivery location is invalid.");
        }
    }

    public void checkZoneAndMinimum(Restaurant restaurant, double deliveryX, double deliveryY,
                                    double subtotal) throws InvalidOrderException {

        if (restaurant.distanceTo(deliveryX, deliveryY) > restaurant.getDeliveryRadiusKm()) {
            throw new InvalidOrderException(String.format(Locale.US,
                    "Delivery location is outside %s's delivery zone (%.1f km).",
                    restaurant.getName(), restaurant.getDeliveryRadiusKm()));
        }

        if (subtotal < restaurant.getMinOrderValue()) {
            throw new InvalidOrderException(String.format(Locale.US,
                    "Minimum order for %s is %.2f NIS.",
                    restaurant.getName(), restaurant.getMinOrderValue()));
        }
    }
}

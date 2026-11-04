package strategy;

import java.util.List;
import domain.Driver;
import domain.Restaurant;

public class NearestDriverStrategy
        implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(
            List<Driver> drivers,
            Restaurant restaurant) {

        Driver nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {

            if (!driver.isAvailable()) {
                continue;
            }

            double distance = restaurant.distanceTo(
                driver.getLocationX(),
                driver.getLocationY()
            );

            if (distance < minDistance) {
                minDistance = distance;
                nearest = driver;
            }
        }

        return nearest;
    }
}
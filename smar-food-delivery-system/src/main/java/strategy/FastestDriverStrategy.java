package strategy;

import java.util.List;
import domain.Driver;
import domain.Restaurant;

public class FastestDriverStrategy
        implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(
            List<Driver> drivers,
            Restaurant restaurant) {

        Driver fastest = null;
        double minTime = Double.MAX_VALUE;

        for (Driver driver : drivers) {

            if (!driver.isAvailable()) {
                continue;
            }

            double distance = restaurant.distanceTo(
                driver.getLocationX(),
                driver.getLocationY()
            );

            double estimatedMinutes =
                (distance / driver.getAverageSpeedKmH()) * 60;

            if (estimatedMinutes < minTime) {
                minTime = estimatedMinutes;
                fastest = driver;
            }
        }

        return fastest;
    }
}
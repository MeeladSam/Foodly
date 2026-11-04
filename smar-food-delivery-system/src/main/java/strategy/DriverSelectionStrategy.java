package strategy;

import java.util.List;
import domain.Driver;
import domain.Restaurant;

public interface DriverSelectionStrategy {

    Driver selectDriver(
        List<Driver> drivers,
        Restaurant restaurant
    );
}
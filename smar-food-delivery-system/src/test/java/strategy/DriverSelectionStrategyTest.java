package strategy;

import domain.Driver;
import domain.DriverStatus;
import domain.Restaurant;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DriverSelectionStrategyTest {

    private final Restaurant restaurant = new Restaurant(
        99, "Test", "Test Restaurant", "Test Address",
        true, 0, 0, 10, 0
    );

    @Test
    void strategiesCanChooseDifferentDrivers() {
        Driver nearSlow = new Driver(
            1, "Near Slow", 1, 0,
            DriverStatus.AVAILABLE, 5
        );

        Driver farFast = new Driver(
            2, "Far Fast", 3, 0,
            DriverStatus.AVAILABLE, 60
        );

        List<Driver> drivers = List.of(nearSlow, farFast);

        assertEquals(1,
            new NearestDriverStrategy()
                .selectDriver(drivers, restaurant).getId()
        );

        assertEquals(2,
            new FastestDriverStrategy()
                .selectDriver(drivers, restaurant).getId()
        );
    }

    @Test
    void busyDriverIsIgnored() {
        Driver busy = new Driver(
            1, "Busy", 0, 0,
            DriverStatus.BUSY, 100
        );

        Driver available = new Driver(
            2, "Available", 5, 0,
            DriverStatus.AVAILABLE, 30
        );

        List<Driver> drivers = List.of(busy, available);

        assertEquals(2,
            new NearestDriverStrategy()
                .selectDriver(drivers, restaurant).getId()
        );

        assertEquals(2,
            new FastestDriverStrategy()
                .selectDriver(drivers, restaurant).getId()
        );
    }

    @Test
    void noAvailableDriversReturnsNull() {
        List<Driver> drivers = List.of();

        assertNull(new NearestDriverStrategy()
            .selectDriver(drivers, restaurant));

        assertNull(new FastestDriverStrategy()
            .selectDriver(drivers, restaurant));
    }

    @Test
    void invalidSpeedIsRejected() {
        assertThrows(IllegalArgumentException.class,
            () -> new Driver(
                1, "Invalid", 0, 0,
                DriverStatus.AVAILABLE, 0
            )
        );
    }
}
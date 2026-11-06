package domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class DriverTypesTest {

    private Order orderWithItems(int count) {
        return new Order(1, 1, "Street 1, Tulkarm", 2.0, 30.0,
                List.of(new OrderItem(1, "Beef Burger", count, 25.0)));
    }

    @Test
    void eachDriverReportsItsType() {
        assertEquals(DriverType.BICYCLE,
                new BicycleDriver(1, "B", 0, 0, DriverStatus.AVAILABLE).getType());
        assertEquals(DriverType.MOTORCYCLE,
                new MotorcycleDriver(2, "M", 0, 0, DriverStatus.AVAILABLE).getType());
        assertEquals(DriverType.CAR,
                new CarDriver(3, "C", 0, 0, DriverStatus.AVAILABLE).getType());
        assertEquals(DriverType.ELECTRIC_VEHICLE,
                new ElectricVehicleDriver(4, "E", 0, 0, DriverStatus.AVAILABLE, 20).getType());
    }

    @Test
    void eachTypeHasItsDefaultSpeed() {
        assertEquals(15.0, new BicycleDriver(1, "B", 0, 0, DriverStatus.AVAILABLE)
                .getAverageSpeedKmH(), 0.001);
        assertEquals(40.0, new MotorcycleDriver(2, "M", 0, 0, DriverStatus.AVAILABLE)
                .getAverageSpeedKmH(), 0.001);
        assertEquals(35.0, new CarDriver(3, "C", 0, 0, DriverStatus.AVAILABLE)
                .getAverageSpeedKmH(), 0.001);
        assertEquals(35.0, new ElectricVehicleDriver(4, "E", 0, 0, DriverStatus.AVAILABLE, 20)
                .getAverageSpeedKmH(), 0.001);
    }

    @Test
    void bicycleHasLimitedDistance() {
        Driver bicycle = new BicycleDriver(1, "B", 0, 0, DriverStatus.AVAILABLE);

        assertTrue(bicycle.canDeliver(orderWithItems(1), 5.0));
        assertFalse(bicycle.canDeliver(orderWithItems(1), 5.1));
    }

    @Test
    void bicycleCarriesSmallOrdersOnly() {
        Driver bicycle = new BicycleDriver(1, "B", 0, 0, DriverStatus.AVAILABLE);

        assertTrue(bicycle.canDeliver(orderWithItems(5), 1.0));
        assertFalse(bicycle.canDeliver(orderWithItems(6), 1.0));
    }

    @Test
    void motorcycleSupportsMediumDistance() {
        Driver motorcycle = new MotorcycleDriver(2, "M", 0, 0, DriverStatus.AVAILABLE);

        assertTrue(motorcycle.canDeliver(orderWithItems(1), 15.0));
        assertFalse(motorcycle.canDeliver(orderWithItems(1), 15.1));
        assertTrue(motorcycle.canDeliver(orderWithItems(10), 3.0));
        assertFalse(motorcycle.canDeliver(orderWithItems(11), 3.0));
    }

    @Test
    void carSupportsLargerOrdersAndAnyDistance() {
        Driver car = new CarDriver(3, "C", 0, 0, DriverStatus.AVAILABLE);

        assertTrue(car.canDeliver(orderWithItems(50), 100.0));
    }

    @Test
    void electricVehicleNeedsEnoughRange() {
        Driver ev = new ElectricVehicleDriver(4, "E", 0, 0, DriverStatus.AVAILABLE, 10);

        assertTrue(ev.canDeliver(orderWithItems(30), 10.0));
        assertFalse(ev.canDeliver(orderWithItems(1), 10.5));
    }

    @Test
    void electricVehicleBatteryGoesDownAfterTrip() {
        ElectricVehicleDriver ev = new ElectricVehicleDriver(4, "E", 0, 0,
                DriverStatus.AVAILABLE, 10);

        ev.completeTrip(4);

        assertEquals(6.0, ev.getBatteryRangeKm(), 0.001);
        assertFalse(ev.canDeliver(orderWithItems(1), 7));
    }

    @Test
    void batteryNeverDropsBelowZero() {
        ElectricVehicleDriver ev = new ElectricVehicleDriver(4, "E", 0, 0,
                DriverStatus.AVAILABLE, 3);

        ev.completeTrip(10);

        assertEquals(0.0, ev.getBatteryRangeKm(), 0.001);
    }

    @Test
    void negativeBatteryIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricVehicleDriver(4, "E", 0, 0, DriverStatus.AVAILABLE, -1));
    }

    @Test
    void otherTypesIgnoreTrips() {
        Driver bicycle = new BicycleDriver(1, "B", 0, 0, DriverStatus.AVAILABLE);

        bicycle.completeTrip(3);

        assertTrue(bicycle.canDeliver(orderWithItems(1), 5.0));
    }

    @Test
    void plainDriverBehavesLikeCar() {
        Driver driver = new Driver(5, "D", 0, 0, DriverStatus.AVAILABLE);

        assertEquals(DriverType.CAR, driver.getType());
        assertTrue(driver.canDeliver(orderWithItems(40), 80.0));
    }
}

package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import domain.Driver;
import domain.DriverStatus;
import domain.ElectricVehicleDriver;
import domain.Order;
import domain.OrderStatus;
import domain.Restaurant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import persistence.InMemoryDatabase;
import strategy.DriverSelectionStrategy;
import strategy.NearestDriverStrategy;

class DriverTypeAssignmentTest {

    private static final int CUSTOMER = 1;
    private static final int PIZZA_CORNER = 2;
    private static final int MARGHERITA = 4;
    private static final int PASTA_GARDEN = 6;
    private static final int PENNE = 20;
    private static final int GRILL_MASTERS = 8;
    private static final int KEBAB_PLATE = 31;

    private OrderService orders;
    private DriverAssignmentService drivers;

    @BeforeEach
    void setUp() {
        InMemoryDatabase database = new InMemoryDatabase();
        orders = new OrderService(database);
        drivers = new DriverAssignmentService(database);
    }

    private Order confirmed(int restaurant, int item, int quantity, double x, double y)
            throws InvalidOrderException {
        Order order = orders.placeOrder(CUSTOMER, restaurant, "Street 1", x, y,
                Map.of(item, quantity));
        order.setStatus(OrderStatus.CONFIRMED);
        return order;
    }

    private void makeBusy(int... driverIds) {
        for (int id : driverIds) {
            drivers.getDriver(id).setStatus(DriverStatus.BUSY);
        }
    }

    @Test
    void sampleDataHasEveryTypeInEveryCity() {
        assertEquals(domain.DriverType.BICYCLE, drivers.getDriver(6).getType());
        assertEquals(domain.DriverType.ELECTRIC_VEHICLE, drivers.getDriver(7).getType());
        assertEquals(domain.DriverType.MOTORCYCLE, drivers.getDriver(9).getType());
        assertEquals(domain.DriverType.CAR, drivers.getDriver(12).getType());
        assertEquals(domain.DriverType.BICYCLE, drivers.getDriver(14).getType());
    }

    @Test
    void farOrderSkipsBicycleAndLowBatteryCar() throws Exception {
        makeBusy(3);
        Order order = confirmed(PIZZA_CORNER, MARGHERITA, 1, 22.0, 31.0);

        Driver driver = drivers.assignBestDriver(order.getId(), new NearestDriverStrategy());

        assertEquals(9, driver.getId());
        assertEquals(domain.DriverType.MOTORCYCLE, driver.getType());
    }

    @Test
    void largeOrderSkipsBicycleAndMotorcycle() throws Exception {
        makeBusy(3);
        Order order = confirmed(PIZZA_CORNER, MARGHERITA, 11, 22.0, 25.0);

        Driver driver = drivers.assignBestDriver(order.getId(), new NearestDriverStrategy());

        assertEquals(10, driver.getId());
        assertEquals(domain.DriverType.ELECTRIC_VEHICLE, driver.getType());
    }

    @Test
    void unsuitableDriverIsRejectedWithReason() throws Exception {
        Order order = confirmed(PIZZA_CORNER, MARGHERITA, 1, 22.0, 31.0);

        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> drivers.assignDriver(order.getId(), 8));

        assertTrue(ex.getMessage().startsWith("Bicycle drivers can deliver up to 5 km and 5 items"));
        assertNull(order.getAssignedDriverId());
        assertEquals(DriverStatus.AVAILABLE, drivers.getDriver(8).getStatus());
    }

    @Test
    void noSuitableDriverLeavesOrderWaiting() throws Exception {
        makeBusy(2, 3, 7, 12, 13, 15, 16);
        Order order = confirmed(GRILL_MASTERS, KEBAB_PLATE, 1, 26.0, 59.0);

        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> drivers.assignBestDriver(order.getId(), new NearestDriverStrategy()));

        assertEquals("No eligible drivers available.", ex.getMessage());
    }

    @Test
    void electricVehicleBatteryDropsAfterDelivery() throws Exception {
        Order order = confirmed(PASTA_GARDEN, PENNE, 2, 25.0, 2.0);
        drivers.assignDriver(order.getId(), 13);
        ElectricVehicleDriver ev = (ElectricVehicleDriver) drivers.getDriver(13);

        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.DELIVERED);

        Restaurant pastaGarden = new RestaurantService().getRestaurant(PASTA_GARDEN);
        double trip = DriverAssignmentService.tripDistance(ev, pastaGarden, order);

        assertEquals(60.0 - trip, ev.getBatteryRangeKm(), 0.001);
        assertEquals(DriverStatus.AVAILABLE, ev.getStatus());
    }

    @Test
    void cancelledOrderDoesNotUseBattery() throws Exception {
        Order order = orders.placeOrder(CUSTOMER, PASTA_GARDEN, "Street 1", 25.0, 2.0,
                Map.of(PENNE, 2));
        ElectricVehicleDriver ev = (ElectricVehicleDriver) drivers.getDriver(13);

        orders.cancelOrder(order.getId());

        assertEquals(60.0, ev.getBatteryRangeKm(), 0.001);
    }

    @Test
    @SuppressWarnings("unchecked")
    void strategyOnlySeesEligibleDrivers() throws Exception {
        Order order = confirmed(PIZZA_CORNER, MARGHERITA, 1, 22.0, 31.0);
        DriverSelectionStrategy strategy = mock(DriverSelectionStrategy.class);
        when(strategy.selectDriver(anyList(), any())).thenReturn(drivers.getDriver(3));

        drivers.assignBestDriver(order.getId(), strategy);

        ArgumentCaptor<List<Driver>> candidates = ArgumentCaptor.forClass(List.class);
        verify(strategy).selectDriver(candidates.capture(), any());
        assertTrue(candidates.getValue().stream().noneMatch(d -> d.getId() == 8 || d.getId() == 10));
        assertTrue(candidates.getValue().stream().anyMatch(d -> d.getId() == 9));
    }

    @Test
    void tripIsDriverToRestaurantPlusRestaurantToCustomer() throws Exception {
        Order order = confirmed(PIZZA_CORNER, MARGHERITA, 1, 22.0, 31.0);
        Restaurant pizza = new RestaurantService().getRestaurant(PIZZA_CORNER);

        assertEquals(6.0, DriverAssignmentService.tripDistance(drivers.getDriver(3), pizza, order), 0.001);
        assertEquals(Math.hypot(1, 1) + 6.0,
                DriverAssignmentService.tripDistance(drivers.getDriver(10), pizza, order), 0.001);
    }
}

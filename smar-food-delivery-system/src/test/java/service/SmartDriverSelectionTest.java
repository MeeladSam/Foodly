package service;

import domain.Driver;
import domain.DriverStatus;
import domain.Order;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import persistence.DriverRepository;
import persistence.InMemoryDatabase;
import strategy.FastestDriverStrategy;
import strategy.NearestDriverStrategy;

import static org.junit.jupiter.api.Assertions.*;

public class SmartDriverSelectionTest {

    private InMemoryDatabase database;
    private OrderService orderService;
    private DriverAssignmentService assignmentService;

    @BeforeEach
    void setUp() {
        database = new InMemoryDatabase();
        orderService = new OrderService(database);
        assignmentService = new DriverAssignmentService(database);
    }

    private Order createOrder() throws InvalidOrderException {
        Order order = orderService.placeOrder(
            1, 4, "Tulkarm",
            1.0, 31.5,
            Map.of(7, 1)
        );

        order.setStatus(domain.OrderStatus.CONFIRMED);

        return order;
    }

    @Test
    void assignsNearestDriver() throws Exception {
        Order order = createOrder();

        Driver driver = assignmentService.assignBestDriver(
            order.getId(),
            new NearestDriverStrategy()
        );

        assertEquals(1, driver.getId());
        assertEquals(1, order.getAssignedDriverId());
        assertEquals(DriverStatus.BUSY, driver.getStatus());
    }

    @Test
    void assignsFastestDriver() throws Exception {
        Order order = createOrder();

        Driver driver = assignmentService.assignBestDriver(
            order.getId(),
            new FastestDriverStrategy()
        );

        assertEquals(2, driver.getId());
        assertEquals(2, order.getAssignedDriverId());
        assertEquals(DriverStatus.BUSY, driver.getStatus());
    }

    @Test
    void rejectsWhenNoDriversAvailable() throws Exception {
        Order order = createOrder();
        DriverRepository repository = new DriverRepository(database);

        for (Driver driver : repository.findAvailableDrivers()) {
            driver.setStatus(DriverStatus.BUSY);
        }

        assertThrows(
            InvalidOrderException.class,
            () -> assignmentService.assignBestDriver(
                order.getId(),
                new FastestDriverStrategy()
            )
        );

        assertNull(order.getAssignedDriverId());
    }
}
package service;

import domain.DriverStatus;
import domain.Order;
import domain.OrderStatus;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.DriverRepository;
import persistence.InMemoryDatabase;

import static org.junit.jupiter.api.Assertions.*;

public class DriverAssignmentServiceTest {

    private InMemoryDatabase database;
    private OrderService orderService;
    private DriverAssignmentService assignmentService;
    private DriverRepository driverRepository;

    @BeforeEach
    void setUp() {
        database = new InMemoryDatabase();
        orderService = new OrderService(database);
        assignmentService = new DriverAssignmentService(database);
        driverRepository = new DriverRepository(database);
    }


private Order createOrder() throws InvalidOrderException {
    Order order = orderService.placeOrder(
        1, 1, "Tulkarm",
        2.0, 30.0,
        Map.of(1, 1)
    );

    // Simulate the order being confirmed
    order.setStatus(OrderStatus.CONFIRMED);

    return order;
}

    @Test
    void availableDriverCanBeAssigned() throws Exception {
        Order order = createOrder();

        assignmentService.assignDriver(order.getId(), 1);

        assertEquals(1, order.getAssignedDriverId());
        assertEquals(
            DriverStatus.BUSY,
            driverRepository.findById(1).getStatus()
        );
    }

    @Test
    void busyDriverCannotBeAssigned() throws Exception {
        Order order = createOrder();

        assertThrows(
            InvalidOrderException.class,
            () -> assignmentService.assignDriver(order.getId(), 5)
        );

        assertNull(order.getAssignedDriverId());
    }

    @Test
    void unknownDriverIsRejected() throws Exception {
        Order order = createOrder();

        assertThrows(
            InvalidOrderException.class,
            () -> assignmentService.assignDriver(order.getId(), 999)
        );
    }

    @Test
    void unknownOrderIsRejected() {
        assertThrows(
            InvalidOrderException.class,
            () -> assignmentService.assignDriver(999, 1)
        );
    }

    @Test
    void orderCannotReceiveTwoDrivers() throws Exception {
        Order order = createOrder();

        assignmentService.assignDriver(order.getId(), 1);

        assertThrows(
            InvalidOrderException.class,
            () -> assignmentService.assignDriver(order.getId(), 2)
        );

        assertEquals(1, order.getAssignedDriverId());
        assertEquals(
            DriverStatus.AVAILABLE,
            driverRepository.findById(2).getStatus()
        );
    }

    @Test
    void driverCannotBeAssignedTwice() throws Exception {
        Order first = createOrder();
        Order second = createOrder();

        assignmentService.assignDriver(first.getId(), 1);

        assertThrows(
            InvalidOrderException.class,
            () -> assignmentService.assignDriver(second.getId(), 1)
        );
    }


@Test
void cancelledOrderCannotReceiveDriver() throws Exception {

    Order order = orderService.placeOrder(
        1, 1, "Tulkarm",
        2.0, 30.0,
        Map.of(1, 1)
    );

    orderService.cancelOrder(order.getId());

    assertEquals(OrderStatus.CANCELLED, order.getStatus());

    assertThrows(
        InvalidOrderException.class,
        () -> assignmentService.assignDriver(order.getId(), 1)
    );
}


    

@Test
void pendingOrderCannotReceiveDriver() throws Exception {

    Order order = orderService.placeOrder(
        1, 1, "Tulkarm",
        2.0, 30.0,
        Map.of(1, 1)
    );

    assertEquals(OrderStatus.PENDING, order.getStatus());

    assertThrows(
        InvalidOrderException.class,
        () -> assignmentService.assignDriver(order.getId(), 1)
    );

    assertNull(order.getAssignedDriverId());

    assertEquals(
        DriverStatus.AVAILABLE,
        driverRepository.findById(1).getStatus()
    );
}

    
}
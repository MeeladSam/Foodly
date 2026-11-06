
package service;

import domain.ExpressOrder;
import domain.Order;
import domain.OrderProcessingMode;
import domain.OrderStatus;
import domain.PaymentMethod;
import domain.ScheduledOrder;
import domain.StandardOrder;

import org.junit.jupiter.api.Test;

import persistence.InMemoryDatabase;
import persistence.MenuItemRepository;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderTypesTest {

    private static final int CUSTOMER_ID = 1;
    private static final int RESTAURANT_ID = 1;
    private static final int MENU_ITEM_ID = 1;

    private static final double DELIVERY_X = 2.0;
    private static final double DELIVERY_Y = 30.0;

    private static final String ADDRESS = "Street 1, Tulkarm";

    private static final LocalDateTime START = LocalDateTime.of(2026, 1, 15, 10, 0);

    private final AtomicReference<LocalDateTime> clock = new AtomicReference<>(START);

    private OrderService createService(InMemoryDatabase database) {
        TimeService time = mock(TimeService.class);
        when(time.now()).thenAnswer(invocation -> clock.get());

        return new OrderService(
                database,
                new PricingService(new strategy.DistanceDeliveryFee(), time),
                new CashPaymentService(database),
                100,
                TimeUnit.MILLISECONDS
        );
    }

    private void advanceClock(long minutes) {
        clock.set(clock.get().plusMinutes(minutes));
    }

    private Map<Integer, Integer> quantities() {
        return Map.of(MENU_ITEM_ID, 1);
    }

    private double exactCash(
            OrderService service,
            InMemoryDatabase database,
            boolean express) throws InvalidOrderException {

        double subtotal = new MenuItemRepository(database)
                .findById(MENU_ITEM_ID)
                .getPrice();

        return service.quote(
                RESTAURANT_ID,
                DELIVERY_X,
                DELIVERY_Y,
                subtotal,
                express,
                null
        ).getTotal();
    }

    private Order placeNormal(
            OrderService service,
            boolean express) throws InvalidOrderException {

        return service.placeOrder(
                CUSTOMER_ID,
                RESTAURANT_ID,
                ADDRESS,
                DELIVERY_X,
                DELIVERY_Y,
                quantities(),
                express,
                null
        );
    }

    private Order placeScheduled(
            OrderService service,
            InMemoryDatabase database,
            boolean express,
            LocalDateTime scheduledTime) throws InvalidOrderException {

        return service.placeOrder(
                CUSTOMER_ID,
                RESTAURANT_ID,
                ADDRESS,
                DELIVERY_X,
                DELIVERY_Y,
                quantities(),
                express,
                null,
                PaymentMethod.CASH,
                exactCash(service, database, express),
                scheduledTime
        );
    }

    private boolean managerCanSee(
            OrderService service,
            Order order) {

        return service.getManagerAvailableOrders()
                .stream()
                .anyMatch(o -> o.getId() == order.getId());
    }

    // TEST 1: Standard order has the correct type.
    @Test
    void standardOrderHasCorrectType() throws Exception {

        OrderService service = createService(
                new InMemoryDatabase()
        );

        Order order = placeNormal(service, false);

        assertInstanceOf(StandardOrder.class, order);
        assertFalse(order.isExpress());
        assertNull(order.getScheduledDeliveryTime());
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    // TEST 2: Express order has the correct type.
    @Test
    void expressOrderHasCorrectType() throws Exception {

        OrderService service = createService(
                new InMemoryDatabase()
        );

        Order order = placeNormal(service, true);

        assertInstanceOf(ExpressOrder.class, order);
        assertTrue(order.isExpress());
        assertNull(order.getScheduledDeliveryTime());
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    // TEST 3: Express costs more than Standard.
    @Test
    void expressOrderCostsMoreThanStandard() throws Exception {

        OrderService service = createService(
                new InMemoryDatabase()
        );

        Order standard = placeNormal(service, false);
        Order express = placeNormal(service, true);

        assertTrue(
                express.getTotal() > standard.getTotal(),
                "Express order should cost more."
        );
    }

    // TEST 4: Scheduled order stores its placement time.
    @Test
    void scheduledOrderStoresCorrectTime() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        LocalDateTime scheduledTime =
                START.plusMinutes(10);

        Order order = placeScheduled(
                service,
                database,
                false,
                scheduledTime
        );

        assertInstanceOf(ScheduledOrder.class, order);
        assertEquals(
                scheduledTime,
                order.getScheduledDeliveryTime()
        );
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertFalse(order.isExpress());
    }

    // TEST 5: Scheduled and Express can work together.
    @Test
    void scheduledOrderCanAlsoBeExpress() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        LocalDateTime scheduledTime =
                START.plusMinutes(10);

        Order standardScheduled = placeScheduled(
                service, database, false, scheduledTime
        );

        Order expressScheduled = placeScheduled(
                service, database, true, scheduledTime
        );

        assertInstanceOf(
                ScheduledOrder.class,
                expressScheduled
        );

        assertTrue(expressScheduled.isExpress());

        assertEquals(
                scheduledTime,
                expressScheduled.getScheduledDeliveryTime()
        );

        assertTrue(
                expressScheduled.getTotal()
                        > standardScheduled.getTotal()
        );
    }

    // TEST 6: Future scheduled order is hidden from manager.
    @Test
    void futureScheduledOrderIsHiddenFromManager() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        Order order = placeScheduled(
                service,
                database,
                false,
                START.plusMinutes(10)
        );

        assertFalse(managerCanSee(service, order));

        assertTrue(
                service.getAllOrders().stream()
                        .anyMatch(o -> o.getId() == order.getId())
        );

        assertTrue(
                service.getOrdersForCustomer(CUSTOMER_ID)
                        .stream()
                        .anyMatch(o -> o.getId() == order.getId())
        );
    }

    // TEST 7: Manager cannot confirm before scheduled time.
    @Test
    void managerCannotConfirmScheduledOrderEarly() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        Order order = placeScheduled(
                service,
                database,
                false,
                START.plusMinutes(10)
        );

        assertThrows(
                InvalidOrderException.class,
                () -> service.selectProcessingMode(
                        order.getId(),
                        OrderProcessingMode.SIMULATED
                )
        );

        assertEquals(OrderStatus.PENDING, order.getStatus());

        assertEquals(
                OrderProcessingMode.UNDECIDED,
                order.getProcessingMode()
        );
    }

    // TEST 8: Scheduled order becomes visible automatically.
    @Test
    void scheduledOrderBecomesVisibleAtPlacementTime() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        LocalDateTime scheduledTime =
                START.plusMinutes(10);

        Order order = placeScheduled(
                service,
                database,
                false,
                scheduledTime
        );

        assertFalse(managerCanSee(service, order));

        advanceClock(11);

        assertTrue(managerCanSee(service, order));

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    // TEST 9: Manager can confirm after scheduled time.
    @Test
    void managerCanConfirmAfterScheduledTime() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        Order order = placeScheduled(
                service,
                database,
                false,
                START.plusMinutes(10)
        );

        assertFalse(managerCanSee(service, order));

        advanceClock(11);

        service.selectProcessingMode(
                order.getId(),
                OrderProcessingMode.MANUAL
        );

        assertEquals(
                OrderProcessingMode.MANUAL,
                order.getProcessingMode()
        );

        assertEquals(
                OrderStatus.CONFIRMED,
                order.getStatus()
        );
    }

    // TEST 10: Scheduled order can be cancelled early.
    @Test
    void scheduledOrderCanBeCancelledBeforePlacementTime()
            throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        Order order = placeScheduled(
                service,
                database,
                false,
                START.plusMinutes(10)
        );

        service.cancelOrder(order.getId());

        assertEquals(
                OrderStatus.CANCELLED,
                order.getStatus()
        );

        assertThrows(
                InvalidOrderException.class,
                () -> service.selectProcessingMode(
                        order.getId(),
                        OrderProcessingMode.MANUAL
                )
        );
    }

    @Test
    void scheduledTimeInThePastIsRejected() {
        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        assertThrows(InvalidOrderException.class,
                () -> placeScheduled(service, database, false, START.minusMinutes(5)));
        assertTrue(service.getAllOrders().isEmpty());
    }

    @Test
    void scheduledTimeMoreThanADayAheadIsRejected() {
        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        assertThrows(InvalidOrderException.class,
                () -> placeScheduled(service, database, false, START.plusHours(25)));
    }

    @Test
    void scheduledOrderRejectsTimeNotAfterNow() {
        assertThrows(IllegalArgumentException.class,
                () -> new ScheduledOrder(CUSTOMER_ID, RESTAURANT_ID, ADDRESS,
                        DELIVERY_X, DELIVERY_Y, List.of(), START, START));
    }
}

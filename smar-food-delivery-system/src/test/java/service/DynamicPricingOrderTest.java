package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import domain.Order;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;
import strategy.DistanceDeliveryFee;
import strategy.FastestDriverStrategy;
import strategy.NearestDriverStrategy;

class DynamicPricingOrderTest {

    private static final int CUSTOMER = 1;
    private static final int BURGER_HOUSE = 1;
    private static final int BEEF_BURGER = 1;
    private static final int PIZZA_CORNER = 2;
    private static final int MARGHERITA_PIZZA = 4;

    private OrderService serviceAt(int hour) {
        TimeService time = mock(TimeService.class);
        when(time.now()).thenReturn(LocalDateTime.of(2026, 1, 15, hour, 0));
        return new OrderService(new InMemoryDatabase(),
                new PricingService(new DistanceDeliveryFee(), time));
    }

    private Order placeBurgers(OrderService service, boolean express, String promo)
            throws InvalidOrderException {
        return service.placeOrder(CUSTOMER, BURGER_HOUSE, "Street 1, Tulkarm", 2.0, 34.0,
                Map.of(BEEF_BURGER, 2), express, promo);
    }

    @Test
    void normalOrderHasPlainPrice() throws Exception {
        Order order = placeBurgers(serviceAt(10), false, null);

        assertFalse(order.isExpress());
        assertEquals(0.0, order.getDiscount(), 0.001);
        assertEquals(11.0, order.getDeliveryFee(), 0.001);
        assertEquals(order.getSubtotal() + 11.0, order.getTotal(), 0.001);
    }

    @Test
    void peakHourOrderStoresHigherFee() throws Exception {
        Order order = placeBurgers(serviceAt(19), false, null);

        assertEquals(16.5, order.getDeliveryFee(), 0.001);
    }

    @Test
    void expressOrderIsMarkedAndCharged() throws Exception {
        Order order = placeBurgers(serviceAt(10), true, null);

        assertTrue(order.isExpress());
        assertEquals(21.0, order.getDeliveryFee(), 0.001);
    }

    @Test
    void promoCodeIsAppliedToFinalPrice() throws Exception {
        Order order = placeBurgers(serviceAt(10), false, "FOODLY10");
        double subtotal = order.getSubtotal();

        assertEquals(subtotal * 0.10, order.getDiscount(), 0.001);
        assertEquals(subtotal * 0.90 + 11.0, order.getTotal(), 0.001);
    }

    @Test
    void invalidPromoCodeRejectsOrder() {
        OrderService service = serviceAt(10);

        assertThrows(InvalidOrderException.class,
                () -> placeBurgers(service, false, "WRONG"));
        assertTrue(service.getOrdersForCustomer(CUSTOMER).isEmpty());
    }

    @Test
    void minimumOrderUsesSubtotalBeforeDiscount() throws Exception {
        Order order = serviceAt(10).placeOrder(CUSTOMER, PIZZA_CORNER, "Street 1, Nablus",
                22.0, 25.0, Map.of(MARGHERITA_PIZZA, 1), false, "FOODLY10");

        assertEquals(32.0, order.getSubtotal(), 0.001);
        assertEquals(3.2, order.getDiscount(), 0.001);
    }

    @Test
    void quoteMatchesPlacedOrderWithOptions() throws Exception {
        OrderService service = serviceAt(12);
        Order order = placeBurgers(service, true, "FOODLY10");

        assertEquals(order.getTotal(), service.quote(BURGER_HOUSE, 2.0, 34.0,
                order.getSubtotal(), true, "FOODLY10").getTotal(), 0.001);
    }

    @Test
    void expressOrderGetsFastestDriver() throws Exception {
        Order express = placeBurgers(serviceAt(10), true, null);
        Order normal = placeBurgers(serviceAt(10), false, null);

        assertInstanceOf(FastestDriverStrategy.class, DriverAssignmentService.strategyFor(express));
        assertInstanceOf(NearestDriverStrategy.class, DriverAssignmentService.strategyFor(normal));
    }
}

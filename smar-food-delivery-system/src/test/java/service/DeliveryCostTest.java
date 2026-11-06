package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import domain.Order;
import domain.PriceQuote;
import java.util.Map;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;
import java.time.LocalDateTime;
import strategy.DeliveryFeeStrategy;
import strategy.DistanceDeliveryFee;

class DeliveryCostTest {

    private TimeService morning() {
        TimeService time = mock(TimeService.class);
        when(time.now()).thenReturn(LocalDateTime.of(2026, 1, 15, 10, 0));
        return time;
    }

    private OrderService service() {
        return new OrderService(new InMemoryDatabase(),
                new PricingService(new DistanceDeliveryFee(), morning()));
    }

    private static final int CUSTOMER = 1;
    private static final int BURGER_HOUSE = 1;
    private static final int BEEF_BURGER = 1;

    private Order placeOrder(OrderService service, double x, double y)
            throws InvalidOrderException {
        return service.placeOrder(CUSTOMER, BURGER_HOUSE, "Street 1, Tulkarm", x, y,
                Map.of(BEEF_BURGER, 2));
    }

    @Test
    void placedOrderStoresDistanceBasedFee() throws Exception {
        Order order = placeOrder(service(), 2.0, 34.0);

        assertEquals(11.0, order.getDeliveryFee(), 0.001);
    }

    @Test
    void fartherAddressCostsMore() throws Exception {
        OrderService service = service();

        Order near = placeOrder(service, 2.0, 30.0);
        Order far = placeOrder(service, 2.0, 36.0);

        assertEquals(5.0, near.getDeliveryFee(), 0.001);
        assertEquals(14.0, far.getDeliveryFee(), 0.001);
    }

    @Test
    void feeIsIncludedInFinalBill() throws Exception {
        Order order = placeOrder(service(), 2.0, 34.0);

        assertEquals(order.getSubtotal() + 11.0, order.getTotal(), 0.001);
    }

    @Test
    void quoteMatchesPlacedOrder() throws Exception {
        OrderService service = service();
        Order order = placeOrder(service, 4.0, 33.0);

        PriceQuote quote = service.quote(BURGER_HOUSE, 4.0, 33.0, order.getSubtotal());

        assertEquals(order.getDeliveryFee(), quote.getDeliveryFee(), 0.001);
        assertEquals(order.getTotal(), quote.getTotal(), 0.001);
    }

    @Test
    void quoteForUnknownRestaurantIsRejected() {
        OrderService service = service();

        assertThrows(InvalidOrderException.class, () -> service.quote(999, 2.0, 30.0, 20.0));
    }

    @Test
    void rejectedOrderIsNotCharged() {
        DeliveryFeeStrategy strategy = mock(DeliveryFeeStrategy.class);
        OrderService service = new OrderService(new InMemoryDatabase(),
                new PricingService(strategy, morning()));

        assertThrows(InvalidOrderException.class, () -> placeOrder(service, 30.0, 30.0));
        verifyNoInteractions(strategy);
    }

    @Test
    void placeOrderUsesPricingService() throws Exception {
        DeliveryFeeStrategy strategy = mock(DeliveryFeeStrategy.class);
        when(strategy.calculateFee(anyDouble())).thenReturn(3.5);
        OrderService service = new OrderService(new InMemoryDatabase(),
                new PricingService(strategy, morning()));

        Order order = placeOrder(service, 2.0, 34.0);

        verify(strategy).calculateFee(4.0);
        assertEquals(3.5, order.getDeliveryFee(), 0.001);
    }
}

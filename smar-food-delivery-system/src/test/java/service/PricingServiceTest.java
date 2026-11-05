package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import domain.PriceQuote;
import domain.Restaurant;
import org.junit.jupiter.api.Test;
import strategy.DeliveryFeeStrategy;

class PricingServiceTest {

    private final Restaurant burgerHouse = new Restaurant(1, "Burger House", "", "Tulkarm",
            true, 2.0, 30.0, 8.0, 20.0);

    @Test
    void quoteUsesDistanceFromRestaurant() {
        PriceQuote quote = new PricingService().quote(burgerHouse, 2.0, 34.0, 50.0);

        assertEquals(4.0, quote.getDistanceKm(), 0.001);
        assertEquals(11.0, quote.getDeliveryFee(), 0.001);
        assertEquals(50.0, quote.getSubtotal(), 0.001);
        assertEquals(61.0, quote.getTotal(), 0.001);
    }

    @Test
    void quoteUsesTheGivenFeeStrategy() {
        DeliveryFeeStrategy strategy = mock(DeliveryFeeStrategy.class);
        when(strategy.calculateFee(4.0)).thenReturn(7.0);

        PriceQuote quote = new PricingService(strategy).quote(burgerHouse, 2.0, 34.0, 30.0);

        verify(strategy).calculateFee(4.0);
        assertEquals(7.0, quote.getDeliveryFee(), 0.001);
        assertEquals(37.0, quote.getTotal(), 0.001);
    }
}

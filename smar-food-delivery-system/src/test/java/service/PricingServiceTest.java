package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import domain.PriceQuote;
import domain.Restaurant;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import strategy.DeliveryFeeStrategy;
import strategy.DistanceDeliveryFee;

class PricingServiceTest {

    private final Restaurant burgerHouse = new Restaurant(1, "Burger House", "", "Tulkarm",
            true, 2.0, 30.0, 8.0, 20.0);

    private TimeService timeAt(int hour, int minute) {
        TimeService time = mock(TimeService.class);
        when(time.now()).thenReturn(LocalDateTime.of(2026, 1, 15, hour, minute));
        return time;
    }

    private PricingService pricingAt(int hour, int minute) {
        return new PricingService(new DistanceDeliveryFee(), timeAt(hour, minute));
    }

    @Test
    void quoteUsesDistanceFromRestaurant() throws Exception {
        PriceQuote quote = pricingAt(10, 0).quote(burgerHouse, 2.0, 34.0, 50.0, false, null);

        assertEquals(4.0, quote.getDistanceKm(), 0.001);
        assertEquals(11.0, quote.getDeliveryFee(), 0.001);
        assertEquals(50.0, quote.getSubtotal(), 0.001);
        assertEquals(61.0, quote.getTotal(), 0.001);
    }

    @Test
    void quoteUsesTheGivenFeeStrategy() throws Exception {
        DeliveryFeeStrategy strategy = mock(DeliveryFeeStrategy.class);
        when(strategy.calculateFee(4.0)).thenReturn(7.0);

        PriceQuote quote = new PricingService(strategy, timeAt(10, 0))
                .quote(burgerHouse, 2.0, 34.0, 30.0, false, null);

        verify(strategy).calculateFee(4.0);
        assertEquals(7.0, quote.getDeliveryFee(), 0.001);
        assertEquals(37.0, quote.getTotal(), 0.001);
    }

    @Test
    void normalHoursUseNormalPricing() throws Exception {
        PriceQuote quote = pricingAt(10, 0).quote(burgerHouse, 2.0, 34.0, 50.0, false, null);

        assertEquals(List.of("Normal"), quote.getAppliedPricing());
        assertEquals(11.0, quote.getDeliveryFee(), 0.001);
    }

    @Test
    void peakHourRaisesDeliveryFee() throws Exception {
        PriceQuote quote = pricingAt(19, 0).quote(burgerHouse, 2.0, 34.0, 50.0, false, null);

        assertEquals(List.of("Peak hour"), quote.getAppliedPricing());
        assertEquals(16.5, quote.getDeliveryFee(), 0.001);
        assertEquals(66.5, quote.getTotal(), 0.001);
    }

    @Test
    void expressAddsExtraFee() throws Exception {
        PriceQuote quote = pricingAt(10, 0).quote(burgerHouse, 2.0, 34.0, 50.0, true, null);

        assertEquals(List.of("Express"), quote.getAppliedPricing());
        assertTrue(quote.isExpress());
        assertEquals(21.0, quote.getDeliveryFee(), 0.001);
    }

    @Test
    void expressDuringPeakHourAppliesBoth() throws Exception {
        PriceQuote quote = pricingAt(12, 30).quote(burgerHouse, 2.0, 34.0, 50.0, true, null);

        assertEquals(List.of("Peak hour", "Express"), quote.getAppliedPricing());
        assertEquals(26.5, quote.getDeliveryFee(), 0.001);
    }

    @Test
    void promoCodeDiscountsFood() throws Exception {
        PriceQuote quote = pricingAt(10, 0).quote(burgerHouse, 2.0, 34.0, 50.0, false, "FOODLY10");

        assertEquals(5.0, quote.getDiscount(), 0.001);
        assertEquals(11.0, quote.getDeliveryFee(), 0.001);
        assertEquals(56.0, quote.getTotal(), 0.001);
    }

    @Test
    void promoCodeIgnoresCaseAndSpaces() throws Exception {
        PriceQuote quote = pricingAt(10, 0).quote(burgerHouse, 2.0, 34.0, 50.0, false, "  foodly10 ");

        assertEquals(5.0, quote.getDiscount(), 0.001);
    }

    @Test
    void discountDoesNotApplyToDeliveryFee() throws Exception {
        PriceQuote quote = pricingAt(19, 0).quote(burgerHouse, 2.0, 34.0, 50.0, true, "FOODLY10");

        assertEquals(5.0, quote.getDiscount(), 0.001);
        assertEquals(26.5, quote.getDeliveryFee(), 0.001);
        assertEquals(71.5, quote.getTotal(), 0.001);
    }

    @Test
    void noPromoCodeMeansNoDiscount() throws Exception {
        assertEquals(0.0, pricingAt(10, 0)
                .quote(burgerHouse, 2.0, 34.0, 50.0, false, "").getDiscount(), 0.001);
        assertEquals(0.0, pricingAt(10, 0)
                .quote(burgerHouse, 2.0, 34.0, 50.0, false, null).getDiscount(), 0.001);
    }

    @Test
    void invalidPromoCodeIsRejected() {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> pricingAt(10, 0).quote(burgerHouse, 2.0, 34.0, 50.0, false, "FREEFOOD"));

        assertEquals("Promo code 'FREEFOOD' is not valid.", ex.getMessage());
    }

    @Test
    void timeServiceIsAskedForCurrentTime() throws Exception {
        TimeService time = timeAt(10, 0);

        new PricingService(new DistanceDeliveryFee(), time)
                .quote(burgerHouse, 2.0, 34.0, 50.0, false, null);

        verify(time).now();
    }
}

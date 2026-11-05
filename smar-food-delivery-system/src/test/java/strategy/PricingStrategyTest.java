package strategy;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class PricingStrategyTest {

    @Test
    void normalPricingKeepsFee() {
        assertEquals(8.0, new NormalPricing().adjustFee(8.0), 0.001);
    }

    @Test
    void peakHourMultipliesFee() {
        assertEquals(12.0, new PeakHourPricing().adjustFee(8.0), 0.001);
    }

    @Test
    void expressAddsExtraFee() {
        assertEquals(18.0, new ExpressPricing().adjustFee(8.0), 0.001);
    }

    @Test
    void peakHoursAreLunchAndDinner() {
        assertTrue(PeakHourPricing.isPeakHour(LocalTime.of(12, 0)));
        assertTrue(PeakHourPricing.isPeakHour(LocalTime.of(13, 59)));
        assertTrue(PeakHourPricing.isPeakHour(LocalTime.of(18, 0)));
        assertTrue(PeakHourPricing.isPeakHour(LocalTime.of(20, 30)));
    }

    @Test
    void otherHoursAreNotPeak() {
        assertFalse(PeakHourPricing.isPeakHour(LocalTime.of(11, 59)));
        assertFalse(PeakHourPricing.isPeakHour(LocalTime.of(14, 0)));
        assertFalse(PeakHourPricing.isPeakHour(LocalTime.of(17, 59)));
        assertFalse(PeakHourPricing.isPeakHour(LocalTime.of(21, 0)));
        assertFalse(PeakHourPricing.isPeakHour(LocalTime.of(3, 0)));
    }

    @Test
    void percentageDiscountTakesShareOfSubtotal() {
        assertEquals(5.0, new PercentageDiscount(10).calculateDiscount(50.0), 0.001);
        assertEquals(0.0, new NoDiscount().calculateDiscount(50.0), 0.001);
    }

    @Test
    void invalidPercentageIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PercentageDiscount(0));
        assertThrows(IllegalArgumentException.class, () -> new PercentageDiscount(-5));
        assertThrows(IllegalArgumentException.class, () -> new PercentageDiscount(150));
    }
}

package strategy;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DistanceDeliveryFeeTest {

    private final DistanceDeliveryFee fee = new DistanceDeliveryFee();

    @Test
    void zeroDistanceCostsBaseFee() {
        assertEquals(5.00, fee.calculateFee(0), 0.001);
    }

    @Test
    void feeGrowsWithDistance() {
        assertEquals(11.00, fee.calculateFee(4), 0.001);
        assertEquals(8.75, fee.calculateFee(2.5), 0.001);
        assertTrue(fee.calculateFee(6) > fee.calculateFee(3));
    }

    @Test
    void feeIsRoundedToTwoDecimals() {
        assertEquals(7.12, fee.calculateFee(Math.hypot(1, 1)), 0.0001);
    }

    @Test
    void invalidDistanceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> fee.calculateFee(-1));
        assertThrows(IllegalArgumentException.class, () -> fee.calculateFee(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> fee.calculateFee(Double.POSITIVE_INFINITY));
    }
}

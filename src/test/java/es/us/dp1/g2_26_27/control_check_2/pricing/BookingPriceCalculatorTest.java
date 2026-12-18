package es.us.dp1.g2_26_27.control_check_2.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import es.us.dp1.g2_26_27.control_check_2.booking.pricing.BookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.InvalidBookingException;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.StandardBookingPriceCalculator;

public class BookingPriceCalculatorTest {

    // This is your SUT:
    BookingPriceCalculator calculator = new StandardBookingPriceCalculator();

    @Test
    public void testExactHoursOnWeekday() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 10, 0); // Wednesday
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 12, 0);

        double price = calculator.price(20.0, start, end);

        assertEquals(40.0, price, 0.001);
    }

    @Test
    public void testPartialHourIsRoundedUp() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 10, 0); // Wednesday
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 11, 30);

        double price = calculator.price(20.0, start, end);

        assertEquals(40.0, price, 0.001);
    }

    @Test
    public void testLessThanOneHourChargesOneHour() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 10, 0); // Wednesday
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 10, 15);

        double price = calculator.price(20.0, start, end);

        assertEquals(20.0, price, 0.001);
    }

    @Test
    public void testSaturdaySurcharge() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 19, 10, 0); // Saturday
        LocalDateTime end = LocalDateTime.of(2026, 12, 19, 11, 0);

        double price = calculator.price(20.0, start, end);

        assertEquals(30.0, price, 0.001);
    }

    @Test
    public void testSundaySurcharge() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 10, 0); // Sunday
        LocalDateTime end = LocalDateTime.of(2026, 12, 20, 12, 0);

        double price = calculator.price(20.0, start, end);

        assertEquals(60.0, price, 0.001);
    }

    @Test
    public void testThreeHoursHasNoDiscount() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 9, 0); // Wednesday
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 12, 0);

        double price = calculator.price(20.0, start, end);

        assertEquals(60.0, price, 0.001);
    }

    @Test
    public void testFourHoursGetsDiscount() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 9, 0); // Wednesday
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 13, 0);

        double price = calculator.price(20.0, start, end);

        assertEquals(64.0, price, 0.001);
    }

    @Test
    public void testThreeAndHalfHoursRoundsToFourAndGetsDiscount() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 9, 0); // Wednesday
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 12, 30);

        double price = calculator.price(20.0, start, end);

        assertEquals(64.0, price, 0.001);
    }

    @Test
    public void testMoreThanFourHoursOnWeekendGetsBothSurchargeAndDiscount() throws InvalidBookingException {
        LocalDateTime start = LocalDateTime.of(2026, 12, 19, 9, 0); // Saturday
        LocalDateTime end = LocalDateTime.of(2026, 12, 19, 14, 0); // 5 hours

        double price = calculator.price(20.0, start, end);

        // 5 * 20.0 = 100.0; * 1.5 = 150.0; * 0.8 = 120.0
        assertEquals(120.0, price, 0.001);
    }

    @Test
    public void testEndBeforeStartThrowsInvalidBookingException() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 10, 0);

        assertThrows(InvalidBookingException.class, () -> calculator.price(20.0, start, end));
    }

    @Test
    public void testEndEqualToStartThrowsInvalidBookingException() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 16, 10, 0);

        assertThrows(InvalidBookingException.class, () -> calculator.price(20.0, start, end));
    }

    @Test
    public void testOvernightBookingThrowsInvalidBookingException() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 23, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 17, 1, 0);

        assertThrows(InvalidBookingException.class, () -> calculator.price(20.0, start, end));
    }

    public void setCalculator(BookingPriceCalculator value) {
        this.calculator = value;
    }
}

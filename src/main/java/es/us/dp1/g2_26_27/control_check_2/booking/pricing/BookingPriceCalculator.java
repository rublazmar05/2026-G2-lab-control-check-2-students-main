package es.us.dp1.g2_26_27.control_check_2.booking.pricing;

import java.time.LocalDateTime;

public interface BookingPriceCalculator {

    /**
     * Computes the price of booking a classroom from start to end: every started
     * hour is charged at the hourly rate of the classroom; bookings that start on a
     * Saturday or a Sunday have a surcharge of 50%; and bookings of 4 charged hours
     * or more have a discount of 20% on the total.
     *
     * @throws InvalidBookingException if end is not after start, or if start and
     *         end are not on the same day.
     */
    double price(double hourlyRate, LocalDateTime start, LocalDateTime end) throws InvalidBookingException;

}

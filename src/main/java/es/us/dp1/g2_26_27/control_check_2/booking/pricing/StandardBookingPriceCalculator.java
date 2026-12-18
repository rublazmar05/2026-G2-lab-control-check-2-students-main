package es.us.dp1.g2_26_27.control_check_2.booking.pricing;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;

public class StandardBookingPriceCalculator implements BookingPriceCalculator {

    @Override
    public double price(double hourlyRate, LocalDateTime start, LocalDateTime end) throws InvalidBookingException {
        if (!end.isAfter(start) || !start.toLocalDate().equals(end.toLocalDate())) {
            throw new InvalidBookingException();
        }
        long minutes = Duration.between(start, end).toMinutes();
        long hours = (minutes + 59) / 60;
        double price = hours * hourlyRate;
        DayOfWeek day = start.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            price = price * 1.5;
        }
        if (hours >= 4) {
            price = price * 0.8;
        }
        return price;
    }
}

package team.five.evstationbasedrentalsystem.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import team.five.evstationbasedrentalsystem.dto.request.BookingRequest;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class ValidBookingTimeValidator implements ConstraintValidator<ValidBookingTime, BookingRequest> {

    @Override
    public void initialize(ValidBookingTime constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(BookingRequest bookingRequest, ConstraintValidatorContext context) {
        if (bookingRequest == null || bookingRequest.getStartTime() == null || bookingRequest.getEndTime() == null) {
            return true; // Let @NotNull handle null validation
        }

        LocalDateTime startTime = bookingRequest.getStartTime();
        LocalDateTime endTime = bookingRequest.getEndTime();
        LocalDateTime now = LocalDateTime.now();

        // Disable default constraint violation
        context.disableDefaultConstraintViolation();

        boolean isValid = true;

        // Rule 1: End time must be after start time
        if (!endTime.isAfter(startTime)) {
            context.buildConstraintViolationWithTemplate("End time must be after start time")
                    .addPropertyNode("endTime")
                    .addConstraintViolation();
            isValid = false;
        }

        // Rule 2: Minimum rental duration is 1 day
        long rentalDays = ChronoUnit.DAYS.between(startTime.toLocalDate(), endTime.toLocalDate()) + 1;
        if (rentalDays < 1) {
            context.buildConstraintViolationWithTemplate("Minimum rental duration is 1 day")
                    .addPropertyNode("endTime")
                    .addConstraintViolation();
            isValid = false;
        }

        // Rule 3: Start time cannot be in the past (allow 5-minute buffer for processing)
        if (startTime.isBefore(now.minusMinutes(5))) {
            context.buildConstraintViolationWithTemplate("Start time cannot be in the past")
                    .addPropertyNode("startTime")
                    .addConstraintViolation();
            isValid = false;
        }

        // Rule 4: Maximum advance booking is 1 week (7 days)
        long advanceDays = ChronoUnit.DAYS.between(now.toLocalDate(), startTime.toLocalDate());
        if (advanceDays > 7) {
            context.buildConstraintViolationWithTemplate("Cannot book more than 1 week in advance")
                    .addPropertyNode("startTime")
                    .addConstraintViolation();
            isValid = false;
        }

        // Rule 5: Start time and end time must be during business hours (8:00 - 18:00)
        if (!isBusinessHours(startTime)) {
            context.buildConstraintViolationWithTemplate("Start time must be during business hours (8:00-18:00)")
                    .addPropertyNode("startTime")
                    .addConstraintViolation();
            isValid = false;
        }

        if (!isBusinessHours(endTime)) {
            context.buildConstraintViolationWithTemplate("End time must be during business hours (8:00-18:00)")
                    .addPropertyNode("endTime")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }

    private boolean isBusinessHours(LocalDateTime dateTime) {
        int hour = dateTime.getHour();

        // Check if it's during business hours (8:00 - 18:00) - any day of the week
        return hour >= 8 && hour <= 18;
    }
}

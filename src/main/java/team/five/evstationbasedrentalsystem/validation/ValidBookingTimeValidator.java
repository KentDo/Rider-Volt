package team.five.evstationbasedrentalsystem.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import team.five.evstationbasedrentalsystem.dto.request.BookingRequest;

import java.time.Duration;
import java.time.LocalDateTime;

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

        // Rule 2: Minimum duration is 8 hours
        Duration duration = Duration.between(startTime, endTime);
        long hours = duration.toHours();
        if (hours < 8) {
            context.buildConstraintViolationWithTemplate("Booking duration must be at least 8 hours")
                    .addPropertyNode("endTime")
                    .addConstraintViolation();
            isValid = false;
        }

        // Rule 3: Start time should not be too far in the past (allow some buffer for processing)
        if (startTime.isBefore(now.minusMinutes(5))) {
            context.buildConstraintViolationWithTemplate("Start time cannot be in the past")
                    .addPropertyNode("startTime")
                    .addConstraintViolation();
            isValid = false;
        }

        // Rule 4: Maximum advance booking is 2 weeks (14 days)
        Duration advanceBookingDuration = Duration.between(now, startTime);
        long advanceDays = advanceBookingDuration.toDays();
        if (advanceDays > 14) {
            context.buildConstraintViolationWithTemplate("Cannot book more than 2 weeks in advance")
                    .addPropertyNode("startTime")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }
}

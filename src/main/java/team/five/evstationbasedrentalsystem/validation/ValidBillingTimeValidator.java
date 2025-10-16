package team.five.evstationbasedrentalsystem.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class ValidBillingTimeValidator implements ConstraintValidator<ValidBillingTime, CreateBillingRequest> {

    @Override
    public void initialize(ValidBillingTime constraintAnnotation) {
    }

    @Override
    public boolean isValid(CreateBillingRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getStartTime() == null || request.getEndTime() == null) {
            return false;
        }

        Instant now = Instant.now();
        Instant startTime = request.getStartTime();
        Instant endTime = request.getEndTime();

        // Rule 1: Start time must be in the future
        if (startTime.isBefore(now)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Start time must be in the future")
                    .addConstraintViolation();
            return false;
        }

        // Rule 2: End time must be after start time
        if (endTime.isBefore(startTime) || endTime.equals(startTime)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End time must be after start time")
                    .addConstraintViolation();
            return false;
        }

        // Rule 3: Minimum rental period is 1 day
        long daysBetween = ChronoUnit.DAYS.between(startTime, endTime);
        if (daysBetween < 1) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Minimum rental period is 1 day")
                    .addConstraintViolation();
            return false;
        }

        // Rule 4: Maximum advance billing is 1 week (7 days)
        long daysFromNow = ChronoUnit.DAYS.between(now, startTime);
        if (daysFromNow > 7) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Cannot create billing more than 7 days in advance")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}

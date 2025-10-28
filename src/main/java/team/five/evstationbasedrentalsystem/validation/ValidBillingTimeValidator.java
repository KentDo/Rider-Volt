package team.five.evstationbasedrentalsystem.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ValidBillingTimeValidator implements ConstraintValidator<ValidBillingTime, CreateBillingRequest> {

    @Override
    public void initialize(ValidBillingTime constraintAnnotation) {
    }

    @Override
    public boolean isValid(CreateBillingRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getPlannedStartDate() == null || request.getPlannedEndDate() == null) {
            return false;
        }

        LocalDate today = LocalDate.now();
        LocalDate startDate = request.getPlannedStartDate();
        LocalDate endDate = request.getPlannedEndDate();

        // Rule 1: Start time must be in the future
        if (startDate.isBefore(today)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Start date must be today or later")
                    .addConstraintViolation();
            return false;
        }

        // Rule 2: End time must be after start time
        if (!endDate.isAfter(startDate)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("End date must be after start date")
                    .addConstraintViolation();
            return false;
        }

        // Rule 3: Minimum rental period is 1 day
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        if (daysBetween < 1) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Minimum rental period is 1 day")
                    .addConstraintViolation();
            return false;
        }

        // Rule 4: Maximum advance billing is 1 week (7 days)
        long daysFromNow = ChronoUnit.DAYS.between(today, startDate);
        if (daysFromNow > 7) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Cannot create billing more than 7 days in advance")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}

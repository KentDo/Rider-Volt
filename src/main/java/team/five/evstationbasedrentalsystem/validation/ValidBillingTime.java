package team.five.evstationbasedrentalsystem.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidBillingTimeValidator.class)
@Documented
public @interface ValidBillingTime {
    String message() default "Invalid billing time";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

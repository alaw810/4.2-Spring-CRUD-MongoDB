package cat.itacademy.s04.t02.n03.fruit.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidDeliveryDateValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDeliveryDate {
    String message() default "Delivery date must be at least tomorrow";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

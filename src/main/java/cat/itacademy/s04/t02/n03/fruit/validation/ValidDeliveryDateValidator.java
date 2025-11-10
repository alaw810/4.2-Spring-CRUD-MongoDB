package cat.itacademy.s04.t02.n03.fruit.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class ValidDeliveryDateValidator implements ConstraintValidator<ValidDeliveryDate, LocalDate> {

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        return !value.isBefore(tomorrow);
    }
}

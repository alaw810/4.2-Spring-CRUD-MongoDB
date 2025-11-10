package cat.itacademy.s04.t02.n03.fruit.validation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ValidDeliveryDateValidatorTest {
    private final ValidDeliveryDateValidator validator = new ValidDeliveryDateValidator();

    @Test
    void shouldReturnFalseWhenDateIsNull() {
        assertThat(validator.isValid(null, null)).isFalse();
    }

    @Test
    void shouldReturnFalseWhenDateIsBeforeTomorrow() {
        LocalDate today = LocalDate.now();
        assertThat(validator.isValid(today, null)).isFalse();
    }

    @Test
    void shouldReturnTrueWhenDateIsTomorrowOrLater() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertThat(validator.isValid(tomorrow, null)).isTrue();
    }
}

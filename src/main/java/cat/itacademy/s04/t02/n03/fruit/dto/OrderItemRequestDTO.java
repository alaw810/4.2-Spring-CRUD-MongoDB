package cat.itacademy.s04.t02.n03.fruit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderItemRequestDTO (

    @NotBlank(message = "Fruit name is required")
    String fruitName,

    @Positive(message = "Quantity must be positive")
    int quantityInKilos

) {}

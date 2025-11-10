package cat.itacademy.s04.t02.n03.fruit.dto;

import cat.itacademy.s04.t02.n03.fruit.validation.ValidDeliveryDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record OrderRequestDTO (
    @NotBlank(message = "Client name is required")
    String clientName,

    @NotNull(message = "Delivery date is required")
    @ValidDeliveryDate
    LocalDate deliveryDate,

    @NotEmpty(message = "At least one fruit item is required")
    @Valid
    List<OrderItemRequestDTO> items
) {}

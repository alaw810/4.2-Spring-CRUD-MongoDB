package cat.itacademy.s04.t02.n03.fruit.dto;

import cat.itacademy.s04.t02.n03.fruit.validation.ValidDeliveryDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDate;
import java.util.List;

public class OrderRequestDTO {

    @NotBlank(message = "Client name is required")
    private String clientName;

    @ValidDeliveryDate
    private LocalDate deliveryDate;

    @NotEmpty(message = "At least one fruit item is required")
    @Valid
    private List<OrderItemRequestDTO> items;

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public List<OrderItemRequestDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequestDTO> items) {
        this.items = items;
    }
}

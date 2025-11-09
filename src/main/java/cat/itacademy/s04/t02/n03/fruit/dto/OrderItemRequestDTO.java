package cat.itacademy.s04.t02.n03.fruit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class OrderItemRequestDTO {

    @NotBlank(message = "Fruit name is required")
    private String fruitName;

    @Positive(message = "Quantity must be positive")
    private int quantityInKilos;

    public String getFruitName() {
        return fruitName;
    }

    public void setFruitName(String fruitName) {
        this.fruitName = fruitName;
    }

    public int getQuantityInKilos() {
        return quantityInKilos;
    }

    public void setQuantityInKilos(int quantityInKilos) {
        this.quantityInKilos = quantityInKilos;
    }
}

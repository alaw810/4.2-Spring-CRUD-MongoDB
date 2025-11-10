package cat.itacademy.s04.t02.n03.fruit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Document(collection = "orders")

public class Order {

    @Id
    private String id;
    private String clientName;
    private LocalDate deliveryDate;
    private List<OrderItem> items;

    public Order() {}

    public Order(String clientName, LocalDate deliveryDate, List<OrderItem> items) {
        this.clientName = clientName;
        this.deliveryDate = deliveryDate;
        this.items = List.copyOf(items);
    }

    public String getId() {
        return id;
    }

    protected void setId(String id) {
        this.id = id;
    }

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

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public static Order withId(String id, String clientName, LocalDate deliveryDate, List<OrderItem> items) {
        Order order = new Order(clientName, deliveryDate, items);
        order.id = id;
        return order;
    }

}

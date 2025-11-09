package cat.itacademy.s04.t02.n03.fruit.service;

import cat.itacademy.s04.t02.n03.fruit.model.Order;
import cat.itacademy.s04.t02.n03.fruit.model.OrderItem;
import cat.itacademy.s04.t02.n03.fruit.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService{

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order createOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        if (order.getClientName() == null) {
            throw new IllegalArgumentException("Client name is required");
        }

        LocalDate deliveryDate = order.getDeliveryDate();
        if (deliveryDate == null) {
            throw new IllegalArgumentException("Delivery date is required");
        }

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        if (deliveryDate.isBefore(tomorrow)) {
            throw new IllegalArgumentException("Delivery day must be at least tomorrow");
        }

        List<OrderItem> items = order.getItems();
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("At least one fruit item is required");
        }

        for (OrderItem it : items) {
            if (it == null) {
                throw new IllegalArgumentException("Item cannot be null");
            }
            if (it.getFruitName() == null || it.getFruitName().isBlank()) {
                throw new IllegalArgumentException("Fruit name required");
            }
            if (it.getQuantityInKilos() <= 0) {
                throw new IllegalArgumentException("Fruit quantity must be positive");
            }
        }
        return orderRepository.save(order);
    }
}

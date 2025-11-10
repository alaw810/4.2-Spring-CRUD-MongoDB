package cat.itacademy.s04.t02.n03.fruit.service;

import cat.itacademy.s04.t02.n03.fruit.exception.OrderNotFoundException;
import cat.itacademy.s04.t02.n03.fruit.model.Order;
import cat.itacademy.s04.t02.n03.fruit.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService{

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order createOrder(Order order) {
        return orderRepository.save(order);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public Order getOrderById(String id) {
        return findOrderOrThrow(id);
    }

    @Override
    public Order updateOrder(String id, Order updatedOrder) {
        Order existingOrder = findOrderOrThrow(id);

        existingOrder.setClientName(updatedOrder.getClientName());
        existingOrder.setDeliveryDate(updatedOrder.getDeliveryDate());
        existingOrder.setItems(updatedOrder.getItems());

        return orderRepository.save(existingOrder);
    }

    @Override
    public void deleteOrder(String id) {
        orderRepository.delete(findOrderOrThrow(id));
    }

    private Order findOrderOrThrow(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

}

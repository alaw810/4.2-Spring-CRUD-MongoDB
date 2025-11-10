package cat.itacademy.s04.t02.n03.fruit.service;

import cat.itacademy.s04.t02.n03.fruit.model.Order;
import cat.itacademy.s04.t02.n03.fruit.model.OrderItem;
import cat.itacademy.s04.t02.n03.fruit.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Or;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order order;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        OrderItem item = new OrderItem("Apple", 5);
        order = new Order("John Doe", LocalDate.now().plusDays(2), List.of(item));
    }

    @Test
    void createOrder_shouldSaveAndReturnOrder() {
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order savedOrder = orderService.createOrder(order);

        assertThat(savedOrder).isNotNull();
        assertThat(savedOrder.getClientName()).isEqualTo("John Doe");
        assertThat(savedOrder.getItems()).hasSize(1);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void getAllOrders_ShouldReturnList() {
        OrderItem item = new OrderItem("Mango", 2);
        Order order1 = new Order("Alice", LocalDate.now().plusDays(3), List.of(item));
        Order order2 = new Order("Bob", LocalDate.now().plusDays(5), List.of(item));
        when(orderRepository.findAll()).thenReturn(List.of(order1, order2));

        List<Order> orders = orderService.getAllOrders();

        assertThat(orders).isNotNull();
        assertThat(orders).hasSize(2);
        assertThat(orders.get(0).getClientName()).isEqualTo("Alice");
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void getOrderById_WhenExists_ShouldReturnOrder() {
        OrderItem item = new OrderItem("Watermelon", 6);
        Order order = Order.withId("ABC123", "John Doe", LocalDate.now().plusDays(3), List.of(item));
        when(orderRepository.findById("ABC123")).thenReturn(Optional.of(order));

        Order foundOrder = orderService.getOrderById("ABC123");

        assertThat(foundOrder).isNotNull();
        assertThat(foundOrder.getClientName()).isEqualTo("John Doe");
        verify(orderRepository, times(1)).findById("ABC123");
    }

    @Test
    void updateOrder_WhenExists_ShouldReturnUpdatedOrder() {
        OrderItem oldItem = new OrderItem("Apple", 3);
        Order existingOrder = Order.withId("ABC123", "Laura", LocalDate.now().plusDays(3), List.of(oldItem));

        OrderItem newItem = new OrderItem("Banana", 5);
        Order updatedOrder = Order.withId("ABC123", "Laura", LocalDate.now().plusDays(5), List.of(newItem));

        when(orderRepository.findById("ABC123")).thenReturn(Optional.of(existingOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(updatedOrder);

        Order result = orderService.updateOrder("ABC123", updatedOrder);

        assertThat(result).isNotNull();
        assertThat(result.getItems().get(0).getFruitName()).isEqualTo("Banana");
        assertThat(result.getDeliveryDate()).isAfter(LocalDate.now().plusDays(3));

        verify(orderRepository, times(1)).findById("ABC123");
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void deleteOrder_WhenExists_ShouldDeleteSuccessfully() {
        Order order = Order.withId("ABC123", "Maria", LocalDate.now().plusDays(3), List.of(new OrderItem("Peach", 2)));

        when(orderRepository.findById("ABC123")).thenReturn(Optional.of(order));

        orderService.deleteOrder("ABC123");

        verify(orderRepository, times(1)).findById("ABC123");
        verify(orderRepository, times(1)).delete(order);
    }
}

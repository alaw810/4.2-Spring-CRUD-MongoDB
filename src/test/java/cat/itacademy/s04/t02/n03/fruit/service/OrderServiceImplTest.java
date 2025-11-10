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
        order.setId("ORDER1");
        when(orderRepository.findById("ORDER1")).thenReturn(Optional.of(order));

        Order foundOrder = orderService.getOrderById("ORDER1");

        assertThat(foundOrder).isNotNull();
        assertThat(foundOrder.getClientName()).isEqualTo("John Doe");
        verify(orderRepository, times(1)).findById("ORDER1");
    }

}

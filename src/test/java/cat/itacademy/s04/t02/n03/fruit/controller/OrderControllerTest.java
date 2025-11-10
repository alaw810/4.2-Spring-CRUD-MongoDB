package cat.itacademy.s04.t02.n03.fruit.controller;

import cat.itacademy.s04.t02.n03.fruit.dto.OrderItemRequestDTO;
import cat.itacademy.s04.t02.n03.fruit.dto.OrderRequestDTO;
import cat.itacademy.s04.t02.n03.fruit.model.Order;
import cat.itacademy.s04.t02.n03.fruit.model.OrderItem;
import cat.itacademy.s04.t02.n03.fruit.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void cleanDb() {
        orderRepository.deleteAll();
    }

    @Test
    void createOrder_WhenDataIsValid_ShouldReturn201Created() throws Exception {
        OrderRequestDTO request = buildOrder(
                "Jane",
                LocalDate.now().plusDays(2),
                List.of(buildItem("Banana", 5))
        );

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.clientName").value("Jane"))
                .andExpect(jsonPath("$.items[0].fruitName").value("Banana"));
    }

    @Test
    void createOrder_WhenDeliveryDateIsInvalid_ShouldReturn400BadRequest() throws Exception {
        OrderRequestDTO request = buildOrder(
                "Ada",
                LocalDate.now(),
                List.of(buildItem("Apple", 4))
        );

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createOrder_WhenClientNameIsMissing_ShouldReturn400BadRequest() throws Exception {
        OrderRequestDTO request = buildOrder(
                "",
                LocalDate.now().plusDays(2),
                List.of(buildItem("Orange", 3))
        );

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.details.clientName").value("Client name is required"));
    }

    @Test
    void createOrder_WhenItemsListIsEmpty_ShouldReturn400BadRequest() throws Exception {
        OrderRequestDTO request = buildOrder(
                "Laura",
                LocalDate.now().plusDays(2),
                List.of()
        );

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.details.items").value("At least one fruit item is required"));
    }

    @Test
    void createOrder_WhenItemFruitNameIsEmpty_ShouldReturn400BadRequest() throws Exception {
        OrderRequestDTO request = buildOrder(
                "Carlos",
                LocalDate.now().plusDays(3),
                List.of(buildItem("", 5))
        );

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.details['items[0].fruitName']").value("Fruit name is required"));
    }

    @Test
    void createOrder_WhenItemQuantityIsInvalid_ShouldReturn400BadRequest() throws Exception {
        OrderRequestDTO request = buildOrder(
                "Sonia",
                LocalDate.now().plusDays(3),
                List.of(buildItem("Pear", 0))
        );

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.details['items[0].quantityInKilos']").value("Quantity must be positive"));
    }

    @Test
    void getAllOrders_WhenOrdersExist_ShouldReturn200AndList() throws Exception {
        Order order1 = new Order("Alice", LocalDate.now().plusDays(3), List.of(new OrderItem("Mango", 2)));
        Order order2 = new Order("Bob", LocalDate.now().plusDays(5), List.of(new OrderItem("Peach", 4)));
        orderRepository.saveAll(List.of(order1, order2));

        mockMvc.perform(get("/orders")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].clientName").value("Alice"))
                .andExpect(jsonPath("$[1].items[0].fruitName").value("Peach"));
    }

    @Test
    void getAllOrders_WhenNoOrdersExist_ShouldReturn200AndEmptyList() throws Exception {
        mockMvc.perform(get("/orders")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getOrderById_WhenOrderDoesNotExist_ShouldReturn404NotFound() throws Exception {
        String nonExistentId = "507f1f77bcf86cd799439011";

        mockMvc.perform(get("/orders/{id}", nonExistentId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Order not found with id: " + nonExistentId));
    }

    @Test
    void updateOrder_WhenOrderExists_ShouldReturn200AndUpdatedOrder() throws Exception {
        Order existingOrder = new Order("Laura", LocalDate.now().plusDays(3),
                List.of(new OrderItem("Apple", 3)));
        existingOrder = orderRepository.save(existingOrder);

        OrderItemRequestDTO newItem = buildItem("Banana", 5);
        OrderRequestDTO updatedOrder = buildOrder(
                "Laura",
                LocalDate.now().plusDays(5),
                List.of(newItem)
        );

        mockMvc.perform(put("/orders/{id}", existingOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedOrder)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.clientName").value("Laura"))
                .andExpect(jsonPath("$.items[0].fruitName").value("Banana"))
                .andExpect(jsonPath("$.items[0].quantityInKilos").value(5));
    }

    @Test
    void updateOrder_WhenOrderDoesNotExist_ShouldReturn404NotFound() throws Exception {
        String nonExistentId = "507f1f77bcf86cd799439022";
        OrderItemRequestDTO newItem = buildItem("Watermelon", 2);
        OrderRequestDTO updateRequest = buildOrder(
                "John",
                LocalDate.now().plusDays(3),
                List.of(newItem)
        );

        mockMvc.perform(put("/orders/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Order not found with id: " + nonExistentId));
    }

    @Test
    void deleteOrder_WhenOrderDoesNotExist_ShouldReturn404NotFound() throws Exception {
        String nonExistentId = "507f1f77bcf86cd799439033";

        mockMvc.perform(delete("/orders/{id}", nonExistentId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Order not found with id: " + nonExistentId));
    }

    @Test
    void deleteOrder_WhenOrderExists_ShouldReturn204NoContent() throws Exception {
        Order order = new Order("Laura", LocalDate.now().plusDays(2),
                List.of(new OrderItem("Peach", 3)));
        order = orderRepository.save(order);

        mockMvc.perform(delete("/orders/{id}", order.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        assertThat(orderRepository.findById(order.getId())).isEmpty();
    }

    @Test
    void errorResponse_WhenOrderNotFound_ShouldContainStandardMetadata() throws Exception {
        String nonExistentId = "507f1f77bcf86cd799439099";

        ResultActions result = mockMvc.perform(get("/orders/{id}", nonExistentId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Order not found with id: " + nonExistentId));

        expectErrorMetadata(result, 404, "/orders/" + nonExistentId);
    }

    @Test
    void errorResponse_WhenValidationFails_ShouldContainStandardMetadata() throws Exception {
        OrderRequestDTO invalidRequest = buildOrder(
                "",
                LocalDate.now(),
                List.of(buildItem("", -5))
        );

        ResultActions result = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.details.clientName").value("Client name is required"));

        expectErrorMetadata(result, 400, "/orders");
    }

    private OrderItemRequestDTO buildItem(String fruitName, int quantity) {
        return new OrderItemRequestDTO(fruitName, quantity);
    }

    private OrderRequestDTO buildOrder(String clientName, LocalDate deliveryDate, List<OrderItemRequestDTO> items) {
        return new OrderRequestDTO(clientName, deliveryDate, items);
    }

    private void expectErrorMetadata(ResultActions result, int expectedStatus, String expectedPath) throws Exception {
        result.andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.path").value(expectedPath))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}

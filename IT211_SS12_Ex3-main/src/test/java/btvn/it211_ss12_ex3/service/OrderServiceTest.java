package btvn.it211_ss12_ex3.service;

import btvn.it211_ss12_ex3.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
    }

    @Test
    void getAllOrders_ReturnNonEmptyList() {
        List<Order> orders = orderService.getAllOrders();

        assertNotNull(orders);
        assertFalse(orders.isEmpty());
    }

    @Test
    void getOrderById_Found() {
        Order order = orderService.getOrderById(1L);

        assertNotNull(order);
        assertEquals(1L, order.getId());
        assertEquals("Nguyen Van A", order.getCustomerName());
    }

    @Test
    void getOrderById_NotFound_ThrowException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.getOrderById(999L);
        });

        assertEquals("Không tìm thấy Order với id: 999", exception.getMessage());
    }

    @Test
    void addOrder_Success() {
        Order newOrder = new Order(null, "Le Van C", "Keyboard", 1, 700000.0);

        Order createdOrder = orderService.addOrder(newOrder);

        assertNotNull(createdOrder.getId());
        assertEquals(3L, createdOrder.getId());
        assertEquals("Le Van C", createdOrder.getCustomerName());
        assertEquals(3, orderService.getAllOrders().size());
    }

    @Test
    void updateOrder_Success() {
        Order updateOrder = new Order(null, "Nguyen Van A Updated", "Laptop Gaming", 1, 25000000.0);

        Order result = orderService.updateOrder(1L, updateOrder);

        assertEquals(1L, result.getId());
        assertEquals("Nguyen Van A Updated", result.getCustomerName());
        assertEquals("Laptop Gaming", result.getProduct());
        assertEquals(1, result.getQuantity());
        assertEquals(25000000.0, result.getTotalAmount());
    }

    @Test
    void deleteOrder_RemovesElement() {
        int sizeBefore = orderService.getAllOrders().size();

        orderService.deleteOrder(1L);

        int sizeAfter = orderService.getAllOrders().size();

        assertEquals(sizeBefore - 1, sizeAfter);
        assertThrows(RuntimeException.class, () -> orderService.getOrderById(1L));
    }
}
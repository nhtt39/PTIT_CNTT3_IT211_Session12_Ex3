package btvn.it211_ss12_ex3.controller;

import btvn.it211_ss12_ex3.model.Order;
import btvn.it211_ss12_ex3.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllOrders_ReturnHttp200AndJsonArray() throws Exception {
        Mockito.when(orderService.getAllOrders()).thenReturn(Arrays.asList(
                new Order(1L, "Nguyen Van A", "Laptop", 1, 15000000.0),
                new Order(2L, "Tran Thi B", "Mouse", 2, 500000.0)
        ));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getOrderById_Found_ReturnHttp200() throws Exception {
        Mockito.when(orderService.getOrderById(1L))
                .thenReturn(new Order(1L, "Nguyen Van A", "Laptop", 1, 15000000.0));

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("Nguyen Van A"));
    }

    @Test
    void getOrderById_NotFound_ReturnHttp404() throws Exception {
        Mockito.when(orderService.getOrderById(999L))
                .thenThrow(new RuntimeException("Không tìm thấy Order với id: 999"));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addOrder_ReturnHttp201AndBodyContainsId() throws Exception {
        Order requestOrder = new Order(null, "Le Van C", "Keyboard", 1, 700000.0);
        Order responseOrder = new Order(3L, "Le Van C", "Keyboard", 1, 700000.0);

        Mockito.when(orderService.addOrder(any(Order.class))).thenReturn(responseOrder);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestOrder)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void updateOrder_ReturnHttp200() throws Exception {
        Order requestOrder = new Order(null, "Updated Name", "Laptop Gaming", 1, 25000000.0);
        Order responseOrder = new Order(1L, "Updated Name", "Laptop Gaming", 1, 25000000.0);

        Mockito.when(orderService.updateOrder(eq(1L), any(Order.class))).thenReturn(responseOrder);

        mockMvc.perform(put("/api/orders/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("Updated Name"));
    }

    @Test
    void deleteOrder_ReturnHttp200() throws Exception {
        Mockito.doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isOk());
    }
}
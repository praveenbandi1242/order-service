package com.orderflow.service;

import com.orderflow.client.ProductClient;
import com.orderflow.client.ProductResponse;
import com.orderflow.dto.CreateOrderRequest;
import com.orderflow.dto.OrderResponse;
import com.orderflow.entity.Order;
import com.orderflow.entity.OrderStatus;
import com.orderflow.exception.ResourceNotFoundException;
import com.orderflow.mapper.OrderMapper;
import com.orderflow.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldCreateOrder() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        ProductResponse product = new ProductResponse();
        product.setId(1L);
        product.setName("MacBook Air");
        product.setPrice(BigDecimal.valueOf(50000));
        product.setStock(10);

        Order order = Order.builder()
                .id(1L)
                .productId(1L)
                .quantity(2)
                .totalPrice(BigDecimal.valueOf(100000))
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .build();

        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .quantity(2)
                .totalPrice(BigDecimal.valueOf(100000))
                .status(String.valueOf(OrderStatus.CREATED))
                .build();

        when(productClient.getProduct(1L))
                .thenReturn(product);

        when(orderRepository.save(any(Order.class)))
                .thenReturn(order);

        when(orderMapper.toResponse(any(Order.class)))
                .thenReturn(response);

        OrderResponse result = orderService.createOrder(request);

        assertNotNull(result);
        assertEquals("CREATED", result.getStatus());

        verify(productClient).getProduct(1L);
        verify(orderRepository).save(any(Order.class));
        verify(orderMapper).toResponse(any(Order.class));
    }

    @Test
    void shouldReturnOrderById() {

        Order order = Order.builder()
                .id(1L)
                .productId(1L)
                .quantity(2)
                .totalPrice(BigDecimal.valueOf(100000))
                .status(OrderStatus.CREATED)
                .build();

        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .status(String.valueOf(OrderStatus.CREATED))
                .build();

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        OrderResponse result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(orderRepository).findById(1L);
        verify(orderMapper).toResponse(order);
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {

        when(orderRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrderById(100L));

        verify(orderRepository).findById(100L);
    }

    @Test
    void shouldReturnAllOrders() {

        Order order = Order.builder()
                .id(1L)
                .productId(1L)
                .quantity(2)
                .status(OrderStatus.CREATED)
                .build();

        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .status(String.valueOf(OrderStatus.CREATED))
                .build();

        when(orderRepository.findAll())
                .thenReturn(List.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(response);

        List<OrderResponse> result = orderService.getAllOrders();

        assertEquals(1, result.size());

        verify(orderRepository).findAll();
        verify(orderMapper).toResponse(order);
    }

    @Test
    void shouldReturnEmptyListWhenNoOrders() {

        when(orderRepository.findAll())
                .thenReturn(List.of());

        List<OrderResponse> result = orderService.getAllOrders();

        assertTrue(result.isEmpty());

        verify(orderRepository).findAll();
    }

    @Test
    void shouldThrowExceptionWhenCancelOrderNotFound() {

        when(orderRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.cancelOrder(10L));

        verify(orderRepository).findById(10L);
    }
}
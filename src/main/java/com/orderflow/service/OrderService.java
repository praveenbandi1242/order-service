package com.orderflow.service;

import com.orderflow.client.ProductClient;
import com.orderflow.client.ProductResponse;
import com.orderflow.dto.CreateOrderRequest;
import com.orderflow.dto.OrderResponse;
import com.orderflow.exception.ResourceNotFoundException;
import com.orderflow.entity.Order;
import com.orderflow.entity.OrderStatus;
import com.orderflow.mapper.OrderMapper;
import com.orderflow.repository.OrderRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;

    private final OrderMapper orderMapper;

    private final ProductClient productClient;

    @Transactional
//    @Caching(evict = {
//            @CacheEvict(value = "ordersList", allEntries = true)
//    })
    public OrderResponse createOrder(CreateOrderRequest request){

        log.info(
                "Creating Order | productId={} quantity={}",
                request.getProductId(),
                request.getQuantity()
        );

        ProductResponse product = productClient.getProduct(request.getProductId());

        BigDecimal total = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = Order.builder()
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .totalPrice(total)
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .build();

        orderRepository.save(order);

        log.info(
                "Order Created Successfully | id={} totalPrice={}",
                order.getId(),
                order.getTotalPrice()
        );

        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
//    @Cacheable(value = "orders", key = "#id")
    public OrderResponse getOrderById(Long id) {

        log.info("Cache MISS | Fetching order {} from DB", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found with id : " + id));

        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
//    @Cacheable("ordersList")
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Transactional
//    @Caching(evict = {
//            @CacheEvict(value = "orders", key = "#id"),
//            @CacheEvict(value = "ordersList", allEntries = true)
//    })
    public OrderResponse cancelOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found with id : " + id));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return orderMapper.toResponse(order);
        }

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);

        return orderMapper.toResponse(order);
    }

}
package com.retail.retailordersapi.service;

import com.retail.retailordersapi.dto.OrderRequestDTO;
import com.retail.retailordersapi.model.Order;
import com.retail.retailordersapi.model.OrderStatus;
import com.retail.retailordersapi.model.Product;
import com.retail.retailordersapi.repository.OrderRepository;
import com.retail.retailordersapi.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final JmsTemplate jmsTemplate;

    @Value("${app.queue.orders}")
    private String orderQueue;


    @Transactional
    public Order createOrder(OrderRequestDTO dto) {
        Product product = productRepository.findById(dto.productId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + dto.productId()));

        Order order = new Order();
        order.setCustomerName(dto.customerName());
        order.setProduct(product);
        order.setQuantity(dto.quantity());

        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(dto.quantity()));
        order.setTotalAmount(total);

        order.setStatus(OrderStatus.PENDING);

        Order savedOrder = orderRepository.save(order);
        try {
            jmsTemplate.convertAndSend(orderQueue, savedOrder);
            log.info("Order ID {} sent to queue: {}", savedOrder.getId(), orderQueue);
        } catch (Exception e) {
            log.error("Failed to send Order ID {} to queue.", savedOrder.getId(), e);
            throw e;
        }

        return savedOrder;
    }

}
package com.retail.retailordersapi.listener;

import com.retail.retailordersapi.model.Order;
import com.retail.retailordersapi.model.OrderStatus;
import com.retail.retailordersapi.model.Product;
import com.retail.retailordersapi.repository.OrderRepository;
import com.retail.retailordersapi.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryListener {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @JmsListener(destination = "${app.queue.orders}")
    @Transactional
    public void processOrder(Order orderMessage) {
        log.info("CONSUMER: Received Order ID: {}", orderMessage.getId());

        try {
            log.info("CONSUMER: Connecting to Legacy Inventory System...");
            Thread.sleep(5000);


            Order order = orderRepository.findById(orderMessage.getId())
                    .orElseThrow(() -> new RuntimeException("Order not found in DB!"));

            Product product = order.getProduct();
            int requestedQty = order.getQuantity();

            if (product.getStockQuantity() < requestedQty) {
                log.error("CONSUMER: Insufficient stock for Product '{}'. Req: {}, Avail: {}",
                        product.getName(), requestedQty, product.getStockQuantity());

                order.setStatus(OrderStatus.ERROR);
                orderRepository.save(order);
                return;
            }

            int newStock = product.getStockQuantity() - requestedQty;
            product.setStockQuantity(newStock);
            productRepository.save(product);

            order.setStatus(OrderStatus.PROCESSED);
            orderRepository.save(order);

            log.info("CONSUMER: Success! Order ID {} processed. New Stock for '{}': {}",
                    order.getId(), product.getName(), newStock);

        } catch (InterruptedException e) {
            log.error("CONSUMER: Interrupted during sleep", e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("CONSUMER: Unexpected error processing Order ID {}", orderMessage.getId(), e);
        }
    }
}
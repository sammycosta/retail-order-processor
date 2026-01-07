package com.retail.retailordersapi.model;

import com.retail.retailordersapi.model.converter.OrderStatusConverter;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "tb_orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;
    private BigDecimal totalAmount;

    @Convert(converter = OrderStatusConverter.class)
    @Column(name = "status_id", columnDefinition = "INTEGER")
    private OrderStatus status;

}
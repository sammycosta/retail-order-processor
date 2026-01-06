package com.retail.retailordersapi.controller;

import com.retail.retailordersapi.dto.OrderRequestDTO;
import com.retail.retailordersapi.dto.OrderResponseDTO;
import com.retail.retailordersapi.model.Order;
import com.retail.retailordersapi.repository.OrderRepository;
import com.retail.retailordersapi.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO create(@RequestBody @Valid OrderRequestDTO dto) {
        Order order = orderService.createOrder(dto);
        return OrderResponseDTO.fromEntity(order);
    }

    @GetMapping
    public List<OrderResponseDTO> listAll() {
        return orderRepository.findAll().stream()
                .map(OrderResponseDTO::fromEntity)
                .toList();
    }

}
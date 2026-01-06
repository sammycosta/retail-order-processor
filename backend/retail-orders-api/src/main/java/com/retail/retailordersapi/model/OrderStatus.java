package com.retail.retailordersapi.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public enum OrderStatus {

    PENDING(1),
    PROCESSED(2),
    ERROR(3);

    private final Integer id;

    private static final Map<Integer, OrderStatus> ENUM_BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(OrderStatus::getId, Function.identity()));

    public static OrderStatus fromId(Integer id) {
        OrderStatus status = ENUM_BY_ID.get(id);
        if (status == null) {
            throw new IllegalArgumentException("Invalid OrderStatus id: " + id);
        }
        return status;
    }

}

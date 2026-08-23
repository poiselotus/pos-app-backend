package com.sproject.mapper;

import com.sproject.modal.OrderItem;
import com.sproject.payload.dto.OrderItemDTO;

public class OrderItemMapper {
    public static OrderItemDTO toDTO(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }

        return OrderItemDTO.builder()
                .id(orderItem.getId())
                .productId(orderItem.getProduct().getId())
                .product(ProductMapper.toDTO(orderItem.getProduct()))  // Map full product
                .quantity(orderItem.getQuantity())
                .price(orderItem.getPrice())
                .build();
    }
}
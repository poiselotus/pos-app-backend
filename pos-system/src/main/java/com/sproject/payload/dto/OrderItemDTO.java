package com.sproject.payload.dto;

import com.sproject.modal.Order;
import com.sproject.modal.Product;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemDTO {

    private Long id;

    private Integer quantity;

    private Double price;

    private ProductDTO product;

    private Long productId;

    private String productName;

    private Double productPrice;

}

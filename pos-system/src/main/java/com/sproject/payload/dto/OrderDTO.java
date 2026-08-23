package com.sproject.payload.dto;

import com.sproject.domain.PaymentType;
import com.sproject.modal.Branch;
import com.sproject.modal.Customer;
import com.sproject.modal.OrderItem;
import com.sproject.modal.User;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderDTO {

    private Long id;

    private Double totalAmount;

    private LocalDateTime createdAt;

    private Long branchId;

    private String status;

    private UserDto cashier;

    private Customer customer;

    private PaymentType paymentType;

    private List<OrderItemDTO> items;

}

package com.sproject.payload.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sproject.domain.PaymentType;
import com.sproject.modal.Branch;
import com.sproject.modal.Order;
import com.sproject.modal.ShiftReport;
import com.sproject.modal.User;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RefundDTO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne
    private OrderDTO order;

    private Long orderId;

    private String reason;

    private Double amount;

//    private ShiftReport shiftReport;

    private Long shiftReportId;


    private UserDto cashier;

    private String cashierName;

    private BranchDTO branch;

    private Long branchId;

    private PaymentType paymentType;

    private LocalDateTime createdAt;

}

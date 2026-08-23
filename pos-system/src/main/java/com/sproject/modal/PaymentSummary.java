package com.sproject.modal;

import com.sproject.domain.PaymentType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
@Embeddable
public class PaymentSummary {

    @Enumerated(EnumType.STRING)
    private PaymentType type;
    private Double totalAmount;
    private int transactionCount;
    private double percentage;
}

package com.sproject.repository;

import com.sproject.modal.OrderItem;
import com.sproject.payload.dto.OrderItemDTO;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {


}

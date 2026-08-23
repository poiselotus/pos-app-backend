package com.sproject.controller;

import com.sproject.domain.OrderStatus;
import com.sproject.domain.PaymentType;
import com.sproject.payload.dto.OrderDTO;
import com.sproject.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(
            @RequestBody OrderDTO order) throws Exception {
        return ResponseEntity.ok(orderService.createOrder(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(
            @PathVariable Long id) throws Exception {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<OrderDTO>> getOrdersByBranch(
            @PathVariable Long branchId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long cashierId,  // Changed from 'long' to 'Long'
            @RequestParam(required = false) PaymentType paymentType,
            @RequestParam(required = false) OrderStatus orderStatus
    ) throws Exception {
        return ResponseEntity.ok(orderService.getOrdersByBranch(branchId,
                customerId, cashierId, paymentType, orderStatus));
    }

    @GetMapping("/cashier/{cashierId}")  // Changed from /cashier/{id}
    public ResponseEntity<List<OrderDTO>> getOrderByCashier(
            @PathVariable Long cashierId) throws Exception {  // Changed from 'id' to 'cashierId'
        return ResponseEntity.ok(orderService.getOrderByCashier(cashierId));
    }

    @GetMapping("/today/{branchId}")  // Changed from /today/branchId/{id}
    public ResponseEntity<List<OrderDTO>> getTodayOrder(
            @PathVariable Long branchId) throws Exception {  // Changed from 'id' to 'branchId'
        return ResponseEntity.ok(orderService.getTodayOrderByBranch(branchId));
    }

    @GetMapping("/customer/{customerId}")  // Changed from /customer/{id}
    public ResponseEntity<List<OrderDTO>> getCustomersOrder(
            @PathVariable Long customerId) throws Exception {  // Changed from 'id' to 'customerId'
        return ResponseEntity.ok(orderService.getOrderByCustomerId(customerId));
    }

    @GetMapping("/recent/{branchId}")
    public ResponseEntity<List<OrderDTO>> getRecentOrder(
            @PathVariable Long branchId) throws Exception {
        return ResponseEntity.ok(orderService.getTop5RecentOrderByBranchId(branchId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long id) throws Exception {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
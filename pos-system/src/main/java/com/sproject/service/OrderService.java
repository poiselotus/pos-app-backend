package com.sproject.service;

import com.sproject.domain.OrderStatus;
import com.sproject.domain.PaymentType;
import com.sproject.payload.dto.OrderDTO;

import java.util.List;

public interface OrderService {

    OrderDTO createOrder(OrderDTO orderDTO) throws Exception;
    OrderDTO getOrderById(Long id) throws Exception;
    List<OrderDTO> getOrdersByBranch(Long branchId,
                                     Long customerId,
                                     Long cashierId,
                                     PaymentType paymentType,
                                     OrderStatus status) throws Exception;

    List<OrderDTO> getOrderByCashier(Long cashierId);
    void deleteOrder(Long id) throws Exception;
    List<OrderDTO> getTodayOrderByBranch(Long branchId) throws Exception;
    List<OrderDTO> getOrderByCustomerId(Long customerId) throws Exception;
    List<OrderDTO> getTop5RecentOrderByBranchId(long branchId) throws Exception;
}

package com.sproject.mapper;

import com.sproject.modal.*;
import com.sproject.payload.dto.*;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ShiftReportMapper {

    public static ShiftReportDTO toDTO(ShiftReport shiftReport) {
        if (shiftReport == null) {
            return null;
        }

        ShiftReportDTO.ShiftReportDTOBuilder dtoBuilder = ShiftReportDTO.builder()
                .id(shiftReport.getId())
                .shiftStart(shiftReport.getShiftStart())
                .shiftEnd(shiftReport.getShiftEnd())
                // Handle null values and provide defaults
                .totalSales(shiftReport.getTotalSales() != null ? shiftReport.getTotalSales() : 0.0)
                .totalRefunds(shiftReport.getTotalRefunds() != null ? shiftReport.getTotalRefunds() : 0.0)
                .netSale(shiftReport.getNetSale() != null ? shiftReport.getNetSale() : 0.0)
                .totalOrders(shiftReport.getTotalOrders())
                .paymentSummaries(shiftReport.getPaymentSummaries());

        // Map cashier
        if (shiftReport.getCashier() != null) {
            dtoBuilder.cashier(UserMapper.toDTO(shiftReport.getCashier()));
            dtoBuilder.cashierId(shiftReport.getCashier().getId());
        }

        // Map branch
        if (shiftReport.getBranch() != null) {
            dtoBuilder.branch(BranchMapper.toDTO(shiftReport.getBranch()));
            dtoBuilder.branchId(shiftReport.getBranch().getId());
        }

        // Map top selling products
        if (shiftReport.getTopSellingProducts() != null) {
            dtoBuilder.topSellingProducts(
                    shiftReport.getTopSellingProducts().stream()
                            .map(ProductMapper::toDTO)
                            .collect(Collectors.toList())
            );
        }

        // Map recent orders
        if (shiftReport.getRecentOrders() != null) {
            dtoBuilder.recentOrders(
                    shiftReport.getRecentOrders().stream()
                            .map(OrderMapper::toDTO)
                            .collect(Collectors.toList())
            );
        }

        // Map refunds
        if (shiftReport.getRefunds() != null) {
            dtoBuilder.refunds(
                    shiftReport.getRefunds().stream()
                            .map(RefundMapper::toDTO)
                            .collect(Collectors.toList())
            );
        }

        return dtoBuilder.build();
    }

    public static ShiftReport toEntity(ShiftReportDTO shiftReportDTO) {
        if (shiftReportDTO == null) {
            return null;
        }

        ShiftReport.ShiftReportBuilder entityBuilder = ShiftReport.builder()
                .id(shiftReportDTO.getId())
                .shiftStart(shiftReportDTO.getShiftStart())
                .shiftEnd(shiftReportDTO.getShiftEnd())
                .totalSales(shiftReportDTO.getTotalSales() != null ? shiftReportDTO.getTotalSales() : 0.0)
                .totalRefunds(shiftReportDTO.getTotalRefunds() != null ? shiftReportDTO.getTotalRefunds() : 0.0)
                .netSale(shiftReportDTO.getNetSale() != null ? shiftReportDTO.getNetSale() : 0.0)
                .totalOrders(shiftReportDTO.getTotalOrders())
                .paymentSummaries(shiftReportDTO.getPaymentSummaries());

        // Map cashier - UserMapper.toEntity() takes 1 parameter
        if (shiftReportDTO.getCashier() != null) {
            entityBuilder.cashier(UserMapper.toEntity(shiftReportDTO.getCashier()));
        }

        // Map branch - BranchMapper.toEntity() takes 2 parameters (BranchDTO, Store)
        // We need to handle this differently since we don't have Store in the DTO
        if (shiftReportDTO.getBranch() != null) {
            // Option 1: Create a new Branch without Store (if Store is optional)
            Branch branch = new Branch();
            branch.setId(shiftReportDTO.getBranch().getId());
            branch.setName(shiftReportDTO.getBranch().getName());
            branch.setAddress(shiftReportDTO.getBranch().getAddress());
            branch.setPhone(shiftReportDTO.getBranch().getPhone());
            branch.setEmail(shiftReportDTO.getBranch().getEmail());
            branch.setCloseTime(shiftReportDTO.getBranch().getCloseTime());
            branch.setOpenTime(shiftReportDTO.getBranch().getOpenTime());
            branch.setWorkingDays(shiftReportDTO.getBranch().getWorkingDays());
            // Note: Store is not set here
            entityBuilder.branch(branch);
        }

        // Map top selling products - ProductMapper.toEntity() takes 3 parameters
        if (shiftReportDTO.getTopSellingProducts() != null) {
            entityBuilder.topSellingProducts(
                    shiftReportDTO.getTopSellingProducts().stream()
                            .map(productDTO -> {
                                // Since ProductMapper.toEntity() needs Store and Category,
                                // we need to create Product manually
                                Product product = new Product();
                                product.setId(productDTO.getId());
                                product.setName(productDTO.getName());
                                product.setSku(productDTO.getSku());
                                product.setDescription(productDTO.getDescription());
                                product.setMrp(productDTO.getMrp());
                                product.setSellingPrice(productDTO.getSellingPrice());
                                product.setBrand(productDTO.getBrand());
                                product.setImage(productDTO.getImage());
                                // Note: Store and Category are not set here
                                return product;
                            })
                            .collect(Collectors.toList())
            );
        }

        // Map recent orders - OrderMapper only has toDTO, no toEntity
        if (shiftReportDTO.getRecentOrders() != null) {
            entityBuilder.recentOrders(
                    shiftReportDTO.getRecentOrders().stream()
                            .map(orderDTO -> {
                                // Create Order manually since OrderMapper doesn't have toEntity
                                Order order = new Order();
                                order.setId(orderDTO.getId());
                                order.setTotalAmount(orderDTO.getTotalAmount());
                                order.setCreatedAt(orderDTO.getCreatedAt());
                                order.setPaymentType(orderDTO.getPaymentType());
                                // Note: Other relationships are not set here
                                return order;
                            })
                            .collect(Collectors.toList())
            );
        }

        // Map refunds - RefundMapper only has toDTO, no toEntity
        if (shiftReportDTO.getRefunds() != null) {
            entityBuilder.refunds(
                    shiftReportDTO.getRefunds().stream()
                            .map(refundDTO -> {
                                // Create Refund manually since RefundMapper doesn't have toEntity
                                Refund refund = new Refund();
                                refund.setId(refundDTO.getId());
                                refund.setAmount(refundDTO.getAmount());
                                refund.setReason(refundDTO.getReason());
                                refund.setCreatedAt(refundDTO.getCreatedAt());
                                // Note: Other relationships are not set here
                                return refund;
                            })
                            .collect(Collectors.toList())
            );
        }

        return entityBuilder.build();
    }
}
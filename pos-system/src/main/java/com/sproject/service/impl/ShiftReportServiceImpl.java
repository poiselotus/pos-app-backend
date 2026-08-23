package com.sproject.service.impl;

import com.sproject.domain.PaymentType;
import com.sproject.mapper.ShiftReportMapper;
import com.sproject.modal.*;
import com.sproject.payload.dto.ShiftReportDTO;
import com.sproject.repository.OrderRepository;
import com.sproject.repository.RefundRepository;
import com.sproject.repository.ShiftReportRepository;
import com.sproject.repository.UserRepository;
import com.sproject.service.ShiftReportService;
import com.sproject.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftReportServiceImpl implements ShiftReportService {

    private final ShiftReportRepository shiftReportRepository;
    private final UserService userService;
    private final RefundRepository refundRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ShiftReportDTO startShift() throws Exception {
        User currentUser = userService.getCurrentUser();
        LocalDateTime shiftStart = LocalDateTime.now();
        LocalDateTime startOfDay = shiftStart.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = shiftStart.withHour(23).withMinute(59).withSecond(59);

        Optional<ShiftReport> existing = shiftReportRepository.findByCashierAndShiftStartBetween(
                currentUser, startOfDay, endOfDay
        );

        if (existing.isPresent()) {
            throw new Exception("Shift already started for today");
        }

        Branch branch = currentUser.getBranch();

        ShiftReport shiftReport = ShiftReport.builder()
                .cashier(currentUser)
                .shiftStart(shiftStart)
                .branch(branch)
                .totalSales(0.0)
                .totalRefunds(0.0)
                .netSale(0.0)
                .totalOrders(0)
                .build();

        ShiftReport savedReport = shiftReportRepository.save(shiftReport);
        log.info("Shift started for cashier: {} at {}", currentUser.getId(), shiftStart);
        return ShiftReportMapper.toDTO(savedReport);
    }

    @Override
    @Transactional
    public ShiftReportDTO endShift(Long shiftReportId, LocalDateTime shiftEnd) throws Exception {
        User currentUser = userService.getCurrentUser();

        ShiftReport shiftReport = shiftReportRepository
                .findTopByCashierAndShiftEndIsNullOrderByShiftStartDesc(currentUser)
                .orElseThrow(() -> new Exception("Active shift not found"));

        // Use provided shiftEnd or default to now
        LocalDateTime endTime = shiftEnd != null ? shiftEnd : LocalDateTime.now();
        shiftReport.setShiftEnd(endTime);

        log.info("Ending shift for cashier: {}. Start: {}, End: {}",
                currentUser.getId(), shiftReport.getShiftStart(), endTime);

        // Get refunds for this shift
        List<Refund> refunds = refundRepository.findByCashierIdAndCreatedAtBetween(
                currentUser.getId(),
                shiftReport.getShiftStart(),
                endTime
        );

        log.info("Found {} refunds for cashier {} between {} and {}",
                refunds.size(), currentUser.getId(), shiftReport.getShiftStart(), endTime);

        // Calculate total refunds
        double totalRefunds = refunds.stream()
                .mapToDouble(refund -> refund.getAmount() != null ? refund.getAmount() : 0.0)
                .sum();

        // Get orders for this shift
        List<Order> orders = orderRepository.findByCashierAndCreatedAtBetween(
                currentUser, shiftReport.getShiftStart(), endTime
        );

        log.info("Found {} orders for cashier {} between {} and {}",
                orders.size(), currentUser.getId(), shiftReport.getShiftStart(), endTime);

        // Calculate sales totals
        double totalSales = orders.stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();

        int totalOrders = orders.size();
        double netSales = totalSales - totalRefunds;

        // Set all values on the shift report
        shiftReport.setTotalRefunds(totalRefunds);
        shiftReport.setTotalSales(totalSales);
        shiftReport.setTotalOrders(totalOrders);
        shiftReport.setNetSale(netSales);
        shiftReport.setRecentOrders(getRecentOrders(orders));
        shiftReport.setTopSellingProducts(getTopSellingProduct(orders));
        shiftReport.setPaymentSummaries(getPaymentSummaries(orders, totalSales));
        shiftReport.setRefunds(refunds);

        // Log calculated values
        log.info("Calculated values - totalSales: {}, totalRefunds: {}, netSale: {}, totalOrders: {}",
                totalSales, totalRefunds, netSales, totalOrders);

        // Save the shift report
        ShiftReport savedReport = shiftReportRepository.save(shiftReport);
        log.info("Shift report saved with ID: {}", savedReport.getId());

        // Log saved values
        log.info("Saved values - totalSales: {}, totalRefunds: {}, netSale: {}",
                savedReport.getTotalSales(),
                savedReport.getTotalRefunds(),
                savedReport.getNetSale());

        ShiftReportDTO dto = ShiftReportMapper.toDTO(savedReport);
        log.info("DTO values - totalSales: {}, totalRefunds: {}, netSale: {}",
                dto.getTotalSales(),
                dto.getTotalRefunds(),
                dto.getNetSale());

        return dto;
    }

    @Override
    public ShiftReportDTO getShiftReportById(Long id) throws Exception {
        ShiftReport report = shiftReportRepository.findById(id)
                .orElseThrow(() -> new Exception("Shift report not found with given id " + id));

        log.info("Retrieved shift report ID: {}. totalRefunds: {}, totalSales: {}, netSale: {}",
                report.getId(), report.getTotalRefunds(), report.getTotalSales(), report.getNetSale());

        return ShiftReportMapper.toDTO(report);
    }

    @Override
    public List<ShiftReportDTO> getAllShiftReports() {
        List<ShiftReport> reports = shiftReportRepository.findAll();
        log.info("Retrieved {} shift reports", reports.size());
        return reports.stream()
                .map(ShiftReportMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ShiftReportDTO> getShiftReportByBranchId(Long branchId) {
        List<ShiftReport> reports = shiftReportRepository.findByBranchId(branchId);
        log.info("Retrieved {} shift reports for branch ID: {}", reports.size(), branchId);
        return reports.stream()
                .map(ShiftReportMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ShiftReportDTO> getShiftReportByCashierId(Long cashierId) {
        List<ShiftReport> reports = shiftReportRepository.findByCashierId(cashierId);
        log.info("Retrieved {} shift reports for cashier ID: {}", reports.size(), cashierId);
        return reports.stream()
                .map(ShiftReportMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ShiftReportDTO getCurrentShiftProgress(Long cashierId) throws Exception {
        // Get the user (either by cashierId or current user)
        User user;
        if (cashierId != null) {
            user = userRepository.findById(cashierId)
                    .orElseThrow(() -> new Exception("User not found with id: " + cashierId));
        } else {
            user = userService.getCurrentUser();
        }

        // Find active shift
        ShiftReport shiftReport = shiftReportRepository
                .findTopByCashierAndShiftEndIsNullOrderByShiftStartDesc(user)
                .orElseThrow(() -> new Exception("No active shift found for cashier"));

        LocalDateTime now = LocalDateTime.now();
        log.info("Getting current progress for cashier: {} from {} to {}",
                user.getId(), shiftReport.getShiftStart(), now);

        // Get orders from shift start to now
        List<Order> orders = orderRepository.findByCashierAndCreatedAtBetween(
                user, shiftReport.getShiftStart(), now
        );

        // Get refunds from shift start to now
        List<Refund> refunds = refundRepository.findByCashierIdAndCreatedAtBetween(
                user.getId(),
                shiftReport.getShiftStart(),
                now
        );

        log.info("Found {} refunds and {} orders in current progress", refunds.size(), orders.size());

        // Calculate totals
        double totalRefunds = refunds.stream()
                .mapToDouble(refund -> refund.getAmount() != null ? refund.getAmount() : 0.0)
                .sum();

        double totalSales = orders.stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();

        int totalOrders = orders.size();
        double netSales = totalSales - totalRefunds;

        // Update the shift report with current progress
        shiftReport.setTotalRefunds(totalRefunds);
        shiftReport.setTotalSales(totalSales);
        shiftReport.setTotalOrders(totalOrders);
        shiftReport.setNetSale(netSales);
        shiftReport.setRecentOrders(getRecentOrders(orders));
        shiftReport.setTopSellingProducts(getTopSellingProduct(orders));
        shiftReport.setPaymentSummaries(getPaymentSummaries(orders, totalSales));
        shiftReport.setRefunds(refunds);

        // Save the updated progress
        ShiftReport savedReport = shiftReportRepository.save(shiftReport);
        log.info("Current progress saved. totalRefunds: {}, totalSales: {}, netSale: {}",
                totalRefunds, totalSales, netSales);

        return ShiftReportMapper.toDTO(savedReport);
    }

    @Override
    public ShiftReportDTO getShiftByCashierAndDate(Long cashierId, LocalDateTime date) throws Exception {
        User cashier = userRepository.findById(cashierId)
                .orElseThrow(() -> new Exception("Cashier not found with given id " + cashierId));

        LocalDateTime start = date.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = date.withHour(23).withMinute(59).withSecond(59);

        ShiftReport report = shiftReportRepository.findByCashierAndShiftStartBetween(
                cashier, start, end
        ).orElseThrow(() -> new Exception("Shift report not found for cashier on given date"));

        log.info("Retrieved shift report for cashier {} on date {}", cashierId, date);
        return ShiftReportMapper.toDTO(report);
    }

    // Helper methods

    private List<PaymentSummary> getPaymentSummaries(List<Order> orders, double totalSales) {
        if (orders == null || orders.isEmpty() || totalSales == 0) {
            return new ArrayList<>();
        }

        Map<PaymentType, List<Order>> grouped = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getPaymentType() != null ?
                                order.getPaymentType() : PaymentType.CASH
                ));

        List<PaymentSummary> summaries = new ArrayList<>();
        for (Map.Entry<PaymentType, List<Order>> entry : grouped.entrySet()) {
            double amount = entry.getValue().stream()
                    .mapToDouble(Order::getTotalAmount)
                    .sum();
            int transactions = entry.getValue().size();
            double percentage = (amount / totalSales) * 100;

            PaymentSummary ps = new PaymentSummary();
            ps.setType(entry.getKey());
            ps.setTotalAmount(amount);
            ps.setTransactionCount(transactions);
            ps.setPercentage(percentage);
            summaries.add(ps);
        }
        return summaries;
    }

    private List<Product> getTopSellingProduct(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Product, Integer> productSalesMap = new HashMap<>();

        for (Order order : orders) {
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    Product product = item.getProduct();
                    if (product != null) {
                        productSalesMap.put(product,
                                productSalesMap.getOrDefault(product, 0) + item.getQuantity());
                    }
                }
            }
        }

        return productSalesMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<Order> getRecentOrders(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }
        return orders.stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }
}
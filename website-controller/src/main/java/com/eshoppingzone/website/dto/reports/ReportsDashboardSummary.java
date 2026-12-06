package com.eshoppingzone.website.dto.reports;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportsDashboardSummary {
    // Customers
    private long totalCustomers;
    private long activeCustomers;
    private long newCustomers;

    // Merchants
    private long totalMerchants;
    private long activeMerchants;
    private long pendingMerchants;

    // Products
    private long totalProducts;
    private long activeProducts;
    private long outOfStockProducts;

    // Sales
    private BigDecimal totalSales;
    private BigDecimal todaySales;
    private BigDecimal monthlySales;

    // Orders
    private long totalOrders;
    private long pendingOrders;
    private long completedOrders;
    private long cancelledOrders;

    // Deliveries
    private long totalDeliveries;
    private long pendingDeliveries;
    private long inTransitDeliveries;
    private long deliveredDeliveries;
    private long failedDeliveries;

    // Payments
    private long totalTransactions;
    private long successfulPayments;
    private long failedPayments;
    private long refundedPayments;

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }

    public long getActiveCustomers() { return activeCustomers; }
    public void setActiveCustomers(long activeCustomers) { this.activeCustomers = activeCustomers; }

    public long getNewCustomers() { return newCustomers; }
    public void setNewCustomers(long newCustomers) { this.newCustomers = newCustomers; }

    public long getTotalMerchants() { return totalMerchants; }
    public void setTotalMerchants(long totalMerchants) { this.totalMerchants = totalMerchants; }

    public long getActiveMerchants() { return activeMerchants; }
    public void setActiveMerchants(long activeMerchants) { this.activeMerchants = activeMerchants; }

    public long getPendingMerchants() { return pendingMerchants; }
    public void setPendingMerchants(long pendingMerchants) { this.pendingMerchants = pendingMerchants; }

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public long getActiveProducts() { return activeProducts; }
    public void setActiveProducts(long activeProducts) { this.activeProducts = activeProducts; }

    public long getOutOfStockProducts() { return outOfStockProducts; }
    public void setOutOfStockProducts(long outOfStockProducts) { this.outOfStockProducts = outOfStockProducts; }

    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }

    public BigDecimal getTodaySales() { return todaySales; }
    public void setTodaySales(BigDecimal todaySales) { this.todaySales = todaySales; }

    public BigDecimal getMonthlySales() { return monthlySales; }
    public void setMonthlySales(BigDecimal monthlySales) { this.monthlySales = monthlySales; }

    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }

    public long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; }

    public long getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(long completedOrders) { this.completedOrders = completedOrders; }

    public long getCancelledOrders() { return cancelledOrders; }
    public void setCancelledOrders(long cancelledOrders) { this.cancelledOrders = cancelledOrders; }

    public long getTotalDeliveries() { return totalDeliveries; }
    public void setTotalDeliveries(long totalDeliveries) { this.totalDeliveries = totalDeliveries; }

    public long getPendingDeliveries() { return pendingDeliveries; }
    public void setPendingDeliveries(long pendingDeliveries) { this.pendingDeliveries = pendingDeliveries; }

    public long getInTransitDeliveries() { return inTransitDeliveries; }
    public void setInTransitDeliveries(long inTransitDeliveries) { this.inTransitDeliveries = inTransitDeliveries; }

    public long getDeliveredDeliveries() { return deliveredDeliveries; }
    public void setDeliveredDeliveries(long deliveredDeliveries) { this.deliveredDeliveries = deliveredDeliveries; }

    public long getFailedDeliveries() { return failedDeliveries; }
    public void setFailedDeliveries(long failedDeliveries) { this.failedDeliveries = failedDeliveries; }

    public long getTotalTransactions() { return totalTransactions; }
    public void setTotalTransactions(long totalTransactions) { this.totalTransactions = totalTransactions; }

    public long getSuccessfulPayments() { return successfulPayments; }
    public void setSuccessfulPayments(long successfulPayments) { this.successfulPayments = successfulPayments; }

    public long getFailedPayments() { return failedPayments; }
    public void setFailedPayments(long failedPayments) { this.failedPayments = failedPayments; }

    public long getRefundedPayments() { return refundedPayments; }
    public void setRefundedPayments(long refundedPayments) { this.refundedPayments = refundedPayments; }
}

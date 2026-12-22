package model;

import java.io.Serializable;
import java.math.BigDecimal;

public class DashboardStats implements Serializable {
    private static final long serialVersionUID = 1L;

    private int pendingAppointments;
    private int activeRepairOrders;
    private int totalCustomers;
    private int lowStockPartsCount;
    private BigDecimal monthlyRevenue = BigDecimal.ZERO;
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    public DashboardStats() {
    }

    public DashboardStats(int pendingAppointments, int activeRepairOrders, int totalCustomers, int lowStockPartsCount,
            BigDecimal monthlyRevenue, BigDecimal totalRevenue) {
        this.pendingAppointments = pendingAppointments;
        this.activeRepairOrders = activeRepairOrders;
        this.totalCustomers = totalCustomers;
        this.lowStockPartsCount = lowStockPartsCount;
        this.monthlyRevenue = monthlyRevenue;
        this.totalRevenue = totalRevenue;
    }

    public int getPendingAppointments() {
        return pendingAppointments;
    }

    public void setPendingAppointments(int pendingAppointments) {
        this.pendingAppointments = pendingAppointments;
    }

    public int getActiveRepairOrders() {
        return activeRepairOrders;
    }

    public void setActiveRepairOrders(int activeRepairOrders) {
        this.activeRepairOrders = activeRepairOrders;
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public int getLowStockPartsCount() {
        return lowStockPartsCount;
    }

    public void setLowStockPartsCount(int lowStockPartsCount) {
        this.lowStockPartsCount = lowStockPartsCount;
    }

    public BigDecimal getMonthlyRevenue() {
        return monthlyRevenue;
    }

    public void setMonthlyRevenue(BigDecimal monthlyRevenue) {
        this.monthlyRevenue = monthlyRevenue;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    @Override
    public String toString() {
        return "DashboardStats [pendingAppointments=" + pendingAppointments
                + ", activeRepairOrders=" + activeRepairOrders + ", totalCustomers=" + totalCustomers
                + ", lowStockPartsCount=" + lowStockPartsCount + ", monthlyRevenue=" + monthlyRevenue
                + ", totalRevenue=" + totalRevenue + "]";
    }
}

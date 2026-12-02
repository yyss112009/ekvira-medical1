package com.ekvira.medical.dto;

import java.util.List;
import java.util.Map;

public class DashboardStatsDto {
    private long todayCustomers;
    private long lowStockCount;
    private long upcomingPaymentsCount;
    private double todayRevenue;
    private double totalRevenue;
    private double totalUdhar;
    private List<Map<String, Object>> weeklyRevenue;

    public DashboardStatsDto() {}

    public long getTodayCustomers() { return todayCustomers; }
    public void setTodayCustomers(long todayCustomers) { this.todayCustomers = todayCustomers; }

    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long lowStockCount) { this.lowStockCount = lowStockCount; }

    public long getUpcomingPaymentsCount() { return upcomingPaymentsCount; }
    public void setUpcomingPaymentsCount(long upcomingPaymentsCount) { this.upcomingPaymentsCount = upcomingPaymentsCount; }

    public double getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(double todayRevenue) { this.todayRevenue = todayRevenue; }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public double getTotalUdhar() { return totalUdhar; }
    public void setTotalUdhar(double totalUdhar) { this.totalUdhar = totalUdhar; }

    public List<Map<String, Object>> getWeeklyRevenue() { return weeklyRevenue; }
    public void setWeeklyRevenue(List<Map<String, Object>> weeklyRevenue) { this.weeklyRevenue = weeklyRevenue; }
}

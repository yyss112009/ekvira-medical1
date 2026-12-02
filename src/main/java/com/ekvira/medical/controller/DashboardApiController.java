package com.ekvira.medical.controller;

import com.ekvira.medical.dto.DashboardStatsDto;
import com.ekvira.medical.model.Bill;
import com.ekvira.medical.repository.AgencyBillRepository;
import com.ekvira.medical.repository.BorrowingRepository;
import com.ekvira.medical.service.BillingService;
import com.ekvira.medical.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    @Autowired
    private BillingService billingService;

    @Autowired
    private StockService stockService;

    @Autowired
    private AgencyBillRepository agencyBillRepository;

    @Autowired
    private BorrowingRepository borrowingRepository;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getStats() {
        DashboardStatsDto stats = new DashboardStatsDto();

        stats.setTodayCustomers(billingService.getTodayCustomersCount());
        stats.setLowStockCount(stockService.getLowStockCount());
        stats.setUpcomingPaymentsCount(agencyBillRepository.countUpcomingAgencyPayments());
        stats.setTodayRevenue(billingService.getTodayRevenue());

        Double totalUdhar = borrowingRepository.sumTotalUnpaidAmount();
        stats.setTotalUdhar(totalUdhar != null ? totalUdhar : 0.0);

        // Sample Weekly Revenue breakdown for chart
        List<Map<String, Object>> weekly = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("EEE");

        double[] sampleAmounts = {14500.0, 16200.0, 18900.0, 15400.0, 19200.0, 21500.0, stats.getTodayRevenue() > 0 ? stats.getTodayRevenue() : 18450.0};
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            Map<String, Object> dayMap = new HashMap<>();
            dayMap.put("day", d.format(dayFmt));
            dayMap.put("date", d.toString());
            dayMap.put("revenue", sampleAmounts[6 - i]);
            weekly.add(dayMap);
        }
        stats.setWeeklyRevenue(weekly);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/today-customers")
    public ResponseEntity<List<Bill>> getTodayCustomers() {
        return ResponseEntity.ok(billingService.getTodayBills());
    }
}

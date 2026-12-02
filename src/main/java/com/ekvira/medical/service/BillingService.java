package com.ekvira.medical.service;

import com.ekvira.medical.dto.BillRequestDto;
import com.ekvira.medical.model.Bill;
import com.ekvira.medical.model.BillItem;
import com.ekvira.medical.model.Stock;
import com.ekvira.medical.repository.BillItemRepository;
import com.ekvira.medical.repository.BillRepository;
import com.ekvira.medical.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BillingService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private BillItemRepository billItemRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockService stockService;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @Transactional
    public Bill createBill(BillRequestDto dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new IllegalArgumentException("Bill must contain at least one medicine item.");
        }

        Bill bill = new Bill();
        // Generate unique bill number: INV-YYYYMMDD-HHMMSS
        String timeCode = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        bill.setBillNumber("INV-" + timeCode);
        bill.setCustomerName(dto.getCustomerName() != null && !dto.getCustomerName().isBlank() ? dto.getCustomerName() : "Walk-in Customer");
        bill.setCustomerMobile(dto.getCustomerMobile());
        bill.setDoctorName(dto.getDoctorName());
        bill.setPaymentMode(dto.getPaymentMode() != null ? dto.getPaymentMode() : "Cash");
        bill.setBillDate(LocalDateTime.now());

        double grandTotal = 0.0;
        List<BillItem> itemsList = new ArrayList<>();

        for (BillRequestDto.BillItemRequest req : dto.getItems()) {
            int qty = req.getQuantity() != null && req.getQuantity() > 0 ? req.getQuantity() : 1;
            double unitPrice = req.getUnitPrice() != null ? req.getUnitPrice() : 0.0;
            double lineTotal = qty * unitPrice;
            grandTotal += lineTotal;

            // Deduct stock if stockId or matching name exists
            if (req.getStockId() != null) {
                Optional<Stock> stockOpt = stockRepository.findById(req.getStockId());
                if (stockOpt.isPresent()) {
                    Stock stock = stockOpt.get();
                    int updatedQty = Math.max(0, stock.getQuantity() - qty);
                    stock.setQuantity(updatedQty);
                    Stock savedStock = stockRepository.save(stock);
                    stockService.checkAndAutoAddToShortList(savedStock);
                }
            } else if (req.getMedicineName() != null && req.getBatchNumber() != null) {
                Optional<Stock> stockOpt = stockRepository.findFirstByMedicineNameAndBatchNumber(
                        req.getMedicineName(), req.getBatchNumber());
                if (stockOpt.isPresent()) {
                    Stock stock = stockOpt.get();
                    int updatedQty = Math.max(0, stock.getQuantity() - qty);
                    stock.setQuantity(updatedQty);
                    Stock savedStock = stockRepository.save(stock);
                    stockService.checkAndAutoAddToShortList(savedStock);
                }
            }

            BillItem item = new BillItem();
            item.setBill(bill);
            item.setMedicineName(req.getMedicineName());
            item.setBatchNumber(req.getBatchNumber() != null ? req.getBatchNumber() : "B-GEN");
            item.setExpiryDate(req.getExpiryDate() != null ? req.getExpiryDate() : "--/--");
            item.setQuantity(qty);
            item.setUnitPrice(unitPrice);
            item.setTotalPrice(lineTotal);
            itemsList.add(item);
        }

        bill.setTotalAmount(grandTotal);
        bill.setItems(itemsList);
        return billRepository.save(bill);
    }

    public List<Bill> getAllBills() {
        return billRepository.findAllByOrderByBillDateDesc();
    }

    public Optional<Bill> getBillById(Long id) {
        return billRepository.findById(id);
    }

    public List<Bill> getTodayBills() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        return billRepository.findByBillDateBetweenOrderByBillDateDesc(start, end);
    }

    public long getTodayCustomersCount() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        return billRepository.countTodayCustomers(start, end);
    }

    public double getTodayRevenue() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        Double revenue = billRepository.sumTodayRevenue(start, end);
        return revenue != null ? revenue : 0.0;
    }

    public byte[] getBillPdf(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found with ID: " + billId));
        return pdfGeneratorService.generateCustomerBillPdf(bill);
    }

    public List<Bill> getBillsByMonth(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.atEndOfMonth().atTime(LocalTime.MAX);
        return billRepository.findByBillDateBetweenOrderByBillDateDesc(start, end);
    }

    public List<Map<String, Object>> getMonthlyArchiveList() {
        List<Bill> allBills = billRepository.findAllByOrderByBillDateDesc();
        Map<String, List<Bill>> monthGroups = new LinkedHashMap<>();
        DateTimeFormatter keyFmt = DateTimeFormatter.ofPattern("yyyy-MM");
        DateTimeFormatter nameFmt = DateTimeFormatter.ofPattern("MMMM yyyy");

        for (Bill b : allBills) {
            if (b.getBillDate() != null) {
                String key = b.getBillDate().format(keyFmt);
                monthGroups.computeIfAbsent(key, k -> new ArrayList<>()).add(b);
            }
        }

        // Guarantee at least the past 6 months exist in history archive
        LocalDate now = LocalDate.now();
        for (int i = 0; i < 6; i++) {
            LocalDate m = now.minusMonths(i);
            String key = m.format(keyFmt);
            monthGroups.putIfAbsent(key, new ArrayList<>());
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<String, List<Bill>> entry : monthGroups.entrySet()) {
            String[] parts = entry.getKey().split("-");
            int yr = Integer.parseInt(parts[0]);
            int mn = Integer.parseInt(parts[1]);
            YearMonth ym = YearMonth.of(yr, mn);

            List<Bill> bList = entry.getValue();
            double totalRev = bList.stream().mapToDouble(b -> b.getTotalAmount() != null ? b.getTotalAmount() : 0.0).sum();

            Map<String, Object> map = new HashMap<>();
            map.put("year", yr);
            map.put("month", mn);
            map.put("monthKey", entry.getKey());
            map.put("monthName", ym.format(nameFmt));
            map.put("billCount", bList.size());
            map.put("totalRevenue", totalRev);
            map.put("pdfUrl", "/api/billing/monthly/" + yr + "/" + mn + "/pdf");
            list.add(map);
        }

        list.sort((a, b) -> ((String) b.get("monthKey")).compareTo((String) a.get("monthKey")));
        return list;
    }

    public byte[] getMonthlyBillsPdf(int year, int month) {
        List<Bill> bills = getBillsByMonth(year, month);
        YearMonth ym = YearMonth.of(year, month);
        return pdfGeneratorService.generateMonthlyBillsSummaryPdf(bills, ym);
    }
}

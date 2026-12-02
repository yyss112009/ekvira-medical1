package com.ekvira.medical.controller;

import com.ekvira.medical.model.Borrowing;
import com.ekvira.medical.repository.BorrowingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/borrowing")
public class BorrowingApiController {

    @Autowired
    private BorrowingRepository borrowingRepository;

    @GetMapping
    public ResponseEntity<?> getAllBorrowings() {
        List<Borrowing> list = borrowingRepository.findAllByOrderByIdDesc();
        Double totalUnpaid = borrowingRepository.sumTotalUnpaidAmount();

        Map<String, Object> resp = new HashMap<>();
        resp.put("borrowings", list);
        resp.put("totalUnpaid", totalUnpaid != null ? totalUnpaid : 0.0);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addBorrowing(@RequestBody Borrowing borrowing) {
        if (borrowing.getCustomerName() == null || borrowing.getCustomerName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Customer name is required"));
        }
        if (borrowing.getAmount() == null || borrowing.getAmount() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "Valid borrowing amount is required"));
        }
        if (borrowing.getAddress() == null || borrowing.getAddress().isBlank()) {
            borrowing.setAddress("Chopda");
        }
        borrowing.setCustomerName(borrowing.getCustomerName().trim());
        borrowing.setOriginalAmount(borrowing.getAmount());
        borrowing.setCreditedAmount(0.0);
        borrowing.setStatus("Unpaid");
        borrowing.setCreatedAt(LocalDateTime.now());
        Borrowing saved = borrowingRepository.save(borrowing);
        return ResponseEntity.ok(Map.of("success", true, "message", "Borrowing (Udhar) record saved!", "borrowing", saved));
    }

    @GetMapping("/customer-history")
    public ResponseEntity<?> getCustomerHistory(@RequestParam("name") String customerName) {
        if (customerName == null || customerName.isBlank()) {
            return ResponseEntity.ok(Map.of("history", List.of(), "totalPending", 0.0, "totalOriginal", 0.0, "totalCredited", 0.0));
        }
        List<Borrowing> history = borrowingRepository.findByCustomerNameIgnoreCaseOrderByIdDesc(customerName.trim());
        double totalPending = 0.0;
        double totalOriginal = 0.0;
        double totalCredited = 0.0;
        String latestAddress = "";
        String latestMobile = "";

        for (Borrowing b : history) {
            if (latestAddress.isEmpty() && b.getAddress() != null) latestAddress = b.getAddress();
            if (latestMobile.isEmpty() && b.getMobileNumber() != null) latestMobile = b.getMobileNumber();
            totalOriginal += (b.getOriginalAmount() != null ? b.getOriginalAmount() : b.getAmount());
            totalCredited += (b.getCreditedAmount() != null ? b.getCreditedAmount() : 0.0);
            if (!"Paid".equalsIgnoreCase(b.getStatus())) {
                totalPending += (b.getAmount() != null ? b.getAmount() : 0.0);
            }
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("customerName", customerName.trim());
        resp.put("history", history);
        resp.put("totalPending", totalPending);
        resp.put("totalOriginal", totalOriginal);
        resp.put("totalCredited", totalCredited);
        resp.put("latestAddress", latestAddress);
        resp.put("latestMobile", latestMobile);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/{id}/credit")
    public ResponseEntity<?> creditBorrowing(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Optional<Borrowing> bOpt = borrowingRepository.findById(id);
        if (bOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        double creditAmt = 0.0;
        try {
            creditAmt = Double.parseDouble(String.valueOf(body.get("creditAmount")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid credit amount"));
        }

        if (creditAmt <= 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "Credit amount must be greater than 0"));
        }

        Borrowing b = bOpt.get();
        if (b.getOriginalAmount() == null) {
            b.setOriginalAmount(b.getAmount());
        }

        // Deduct from this customer's total borrowing amount (if creditAmt exceeds this single entry, settle this entry and cascade to other unpaid entries of same customer)
        List<Borrowing> customerRecords = borrowingRepository.findByCustomerNameIgnoreCaseOrderByIdDesc(b.getCustomerName());
        double totalCustomerUnpaid = customerRecords.stream()
                .filter(r -> !"Paid".equalsIgnoreCase(r.getStatus()))
                .mapToDouble(r -> r.getAmount() != null ? r.getAmount() : 0.0)
                .sum();

        if (creditAmt > totalCustomerUnpaid + 0.01) {
            return ResponseEntity.badRequest().body(Map.of("message", "Credit amount (₹ " + creditAmt + ") cannot exceed total borrowing amount (₹ " + String.format("%.2f", totalCustomerUnpaid) + ")"));
        }

        double remainingCredit = creditAmt;

        // First deduct from the clicked record
        double currentAmt = b.getAmount() != null ? b.getAmount() : 0.0;
        double deductHere = Math.min(currentAmt, remainingCredit);
        double newAmt = Math.max(0.0, Math.round((currentAmt - deductHere) * 100.0) / 100.0);
        b.setAmount(newAmt);
        b.setCreditedAmount(b.getCreditedAmount() + deductHere);
        if (newAmt <= 0.0) {
            b.setStatus("Paid");
            b.setPaidDate(LocalDateTime.now());
        }
        borrowingRepository.save(b);
        remainingCredit -= deductHere;

        // If credit covers multiple records of same customer, deduct from remaining unpaid records
        if (remainingCredit > 0.0) {
            for (Borrowing rec : customerRecords) {
                if (rec.getId().equals(b.getId()) || "Paid".equalsIgnoreCase(rec.getStatus())) continue;
                if (remainingCredit <= 0.0) break;
                if (rec.getOriginalAmount() == null) rec.setOriginalAmount(rec.getAmount());

                double rAmt = rec.getAmount() != null ? rec.getAmount() : 0.0;
                double d = Math.min(rAmt, remainingCredit);
                double rNew = Math.max(0.0, Math.round((rAmt - d) * 100.0) / 100.0);
                rec.setAmount(rNew);
                rec.setCreditedAmount(rec.getCreditedAmount() + d);
                if (rNew <= 0.0) {
                    rec.setStatus("Paid");
                    rec.setPaidDate(LocalDateTime.now());
                }
                borrowingRepository.save(rec);
                remainingCredit -= d;
            }
        }

        double newTotalCustomerUnpaid = Math.max(0.0, Math.round((totalCustomerUnpaid - creditAmt) * 100.0) / 100.0);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "₹ " + String.format("%.2f", creditAmt) + " credited! Remaining Borrowing: ₹ " + String.format("%.2f", newTotalCustomerUnpaid),
                "borrowing", b,
                "remainingTotalBorrowing", newTotalCustomerUnpaid
        ));
    }

    @PutMapping("/{id}/mark-paid")
    public ResponseEntity<?> markPaid(@PathVariable Long id) {
        Optional<Borrowing> bOpt = borrowingRepository.findById(id);
        if (bOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Borrowing b = bOpt.get();
        if (b.getOriginalAmount() == null) b.setOriginalAmount(b.getAmount());
        b.setCreditedAmount(b.getCreditedAmount() + (b.getAmount() != null ? b.getAmount() : 0.0));
        b.setAmount(0.0);
        b.setStatus("Paid");
        b.setPaidDate(LocalDateTime.now());
        borrowingRepository.save(b);
        return ResponseEntity.ok(Map.of("success", true, "message", "Udhar marked as Paid / Settled!"));
    }
}

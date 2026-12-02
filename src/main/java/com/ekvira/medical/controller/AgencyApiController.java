package com.ekvira.medical.controller;

import com.ekvira.medical.model.Agency;
import com.ekvira.medical.model.AgencyBill;
import com.ekvira.medical.repository.AgencyBillRepository;
import com.ekvira.medical.repository.AgencyRepository;
import com.ekvira.medical.service.PdfGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/agencies")
public class AgencyApiController {

    @Autowired
    private AgencyRepository agencyRepository;

    @Autowired
    private AgencyBillRepository agencyBillRepository;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @GetMapping
    public ResponseEntity<List<Agency>> getAllAgencies() {
        return ResponseEntity.ok(agencyRepository.findAllByOrderByAgencyNameAsc());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addAgency(@RequestBody Agency agency) {
        if (agency.getAgencyName() == null || agency.getAgencyName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Agency name is required"));
        }
        Agency saved = agencyRepository.save(agency);
        return ResponseEntity.ok(Map.of("success", true, "message", "Agency saved successfully!", "agency", saved));
    }

    @GetMapping("/{id}/bills")
    public ResponseEntity<?> getAgencyBills(@PathVariable Long id) {
        Optional<Agency> agencyOpt = agencyRepository.findById(id);
        if (agencyOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<AgencyBill> bills = agencyBillRepository.findByAgencyIdOrderByIdDesc(id);
        long pendingCount = agencyBillRepository.countByAgencyIdAndStatus(id, "Pending");
        long paidCount = bills.size() - pendingCount;

        Map<String, Object> resp = new HashMap<>();
        resp.put("agency", agencyOpt.get());
        resp.put("bills", bills);
        resp.put("pendingCount", pendingCount);
        resp.put("paidCount", paidCount);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/{agencyId}/bills/add")
    public ResponseEntity<?> addAgencyBill(@PathVariable Long agencyId, @RequestBody AgencyBill bill) {
        Optional<Agency> agencyOpt = agencyRepository.findById(agencyId);
        if (agencyOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        bill.setAgency(agencyOpt.get());
        if (bill.getStatus() == null || bill.getStatus().isBlank()) {
            bill.setStatus("Pending");
        }
        AgencyBill saved = agencyBillRepository.save(bill);
        return ResponseEntity.ok(Map.of("success", true, "message", "Bill added successfully!", "bill", saved));
    }

    @PutMapping("/bills/{billId}/mark-paid")
    public ResponseEntity<?> markBillPaid(@PathVariable Long billId) {
        Optional<AgencyBill> billOpt = agencyBillRepository.findById(billId);
        if (billOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        AgencyBill bill = billOpt.get();
        String todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        bill.setStatus("Paid " + todayStr);
        bill.setPaidDate(todayStr);

        AgencyBill updated = agencyBillRepository.save(bill);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Paid successfully — data is kept, not deleted. Paid date is saved.",
                "bill", updated
        ));
    }

    @GetMapping("/all-bills")
    public ResponseEntity<?> getAllAgenciesBills(@RequestParam(value = "agencyId", required = false) Long agencyId) {
        List<AgencyBill> bills = (agencyId != null)
                ? agencyBillRepository.findByAgencyIdOrderByIdDesc(agencyId)
                : agencyBillRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "id"));

        double totalAmount = 0.0;
        double paidAmount = 0.0;
        double pendingAmount = 0.0;
        int paidCount = 0;
        int pendingCount = 0;

        for (AgencyBill b : bills) {
            double amt = b.getAmount() != null ? b.getAmount() : 0.0;
            totalAmount += amt;
            if (b.getStatus() != null && b.getStatus().toLowerCase().startsWith("paid")) {
                paidAmount += amt;
                paidCount++;
            } else {
                pendingAmount += amt;
                pendingCount++;
            }
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("bills", bills);
        resp.put("totalBills", bills.size());
        resp.put("paidCount", paidCount);
        resp.put("pendingCount", pendingCount);
        resp.put("totalAmount", totalAmount);
        resp.put("paidAmount", paidAmount);
        resp.put("pendingAmount", pendingAmount);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> downloadAllAgenciesPdf(
            @RequestParam(value = "agencyId", required = false) Long agencyId,
            @RequestParam(value = "download", defaultValue = "false") boolean download) {
        List<AgencyBill> bills;
        Agency specificAgency = null;
        String title = "ALL AGENCIES BILLING HISTORY & LEDGER";

        if (agencyId != null) {
            Optional<Agency> opt = agencyRepository.findById(agencyId);
            if (opt.isPresent()) {
                specificAgency = opt.get();
                title = specificAgency.getAgencyName() + " — BILLING HISTORY & LEDGER";
            }
            bills = agencyBillRepository.findByAgencyIdOrderByIdDesc(agencyId);
        } else {
            bills = agencyBillRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "id"));
        }

        byte[] pdfBytes = pdfGeneratorService.generateAgencyBillingLedgerPdf(bills, title, specificAgency);
        String disposition = download ? "attachment" : "inline";
        String filename = (specificAgency != null)
                ? "Agency_" + specificAgency.getAgencyName().replaceAll("[^a-zA-Z0-9]", "_") + "_History.pdf"
                : "All_Agencies_Billing_History.pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadSingleAgencyPdf(
            @PathVariable Long id,
            @RequestParam(value = "download", defaultValue = "false") boolean download) {
        return downloadAllAgenciesPdf(id, download);
    }
}

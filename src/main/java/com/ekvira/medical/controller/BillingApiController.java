package com.ekvira.medical.controller;

import com.ekvira.medical.dto.BillRequestDto;
import com.ekvira.medical.model.Bill;
import com.ekvira.medical.service.BillingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingApiController {

    @Autowired
    private BillingService billingService;

    @GetMapping("/bills")
    public ResponseEntity<List<Bill>> getAllBills() {
        return ResponseEntity.ok(billingService.getAllBills());
    }

    @PostMapping("/create")
    public ResponseEntity<?> createBill(@RequestBody BillRequestDto dto) {
        try {
            Bill savedBill = billingService.createBill(dto);

            // Generate WhatsApp share text & link
            String text = "*NEW EKVIRA MEDICAL CHOPDA*\n" +
                    "Chinch chauwk, Nagalwadi Road, Chopda | Mob: 7020778208\n\n" +
                    "Hello " + savedBill.getCustomerName() + ",\n" +
                    "Bill No: *" + savedBill.getBillNumber() + "*\n" +
                    "Total Amount: *₹ " + String.format("%.2f", savedBill.getTotalAmount()) + "*\n" +
                    "Payment Mode: " + savedBill.getPaymentMode() + "\n\n" +
                    "📄 Download / View Official Tax Invoice PDF:\n" +
                    "/api/billing/" + savedBill.getId() + "/pdf\n\n" +
                    "Thank you for shopping at New Ekvira Medical Chopda!";

            String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8);
            String whatsappUrl;
            if (savedBill.getCustomerMobile() != null && !savedBill.getCustomerMobile().isBlank()) {
                String cleanMob = savedBill.getCustomerMobile().replaceAll("[^0-9]", "");
                if (cleanMob.length() == 10) cleanMob = "91" + cleanMob;
                whatsappUrl = "https://api.whatsapp.com/send?phone=" + cleanMob + "&text=" + encodedText;
            } else {
                whatsappUrl = "https://api.whatsapp.com/send?text=" + encodedText;
            }

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Bill created successfully! Stock has been updated.");
            resp.put("bill", savedBill);
            resp.put("whatsappUrl", whatsappUrl);
            resp.put("shareText", text);
            resp.put("customerMobile", savedBill.getCustomerMobile());
            resp.put("pdfUrl", "/api/billing/" + savedBill.getId() + "/pdf");

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadBillPdf(
            @PathVariable Long id,
            @RequestParam(value = "download", defaultValue = "false") boolean download) {
        byte[] pdfBytes = billingService.getBillPdf(id);
        String disposition = download ? "attachment" : "inline";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=Ekvira_Bill_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/monthly/archive")
    public ResponseEntity<?> getMonthlyArchive() {
        return ResponseEntity.ok(billingService.getMonthlyArchiveList());
    }

    @GetMapping("/monthly/{year}/{month}/pdf")
    public ResponseEntity<byte[]> getMonthlyBillingPdf(
            @PathVariable int year,
            @PathVariable int month,
            @RequestParam(value = "download", defaultValue = "false") boolean download) {
        byte[] pdfBytes = billingService.getMonthlyBillsPdf(year, month);
        String disposition = download ? "attachment" : "inline";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=Ekvira_Monthly_Billing_" + year + "_" + month + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}

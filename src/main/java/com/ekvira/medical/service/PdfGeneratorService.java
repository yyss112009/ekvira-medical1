package com.ekvira.medical.service;

import com.ekvira.medical.model.Bill;
import com.ekvira.medical.model.BillItem;
import com.ekvira.medical.model.SalaryRecord;
import com.ekvira.medical.model.Agency;
import com.ekvira.medical.model.AgencyBill;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfGeneratorService {

    @Value("${store.name:New Ekvira Medical Chopda}")
    private String storeName;

    @Value("${store.address:Chinch chauwk, Nagalwadi Road, Chopda, Chopda-425107, Dist-Jalgaon}")
    private String storeAddress;

    @Value("${store.phone:7020778208}")
    private String storePhone;

    @Value("${store.dl.no:MH-JZ2-184523, MH-JZ2-184524}")
    private String storeDlNo;

    private static final Color TEAL_PRIMARY = new Color(13, 148, 136); // #0d9488
    private static final Color TEAL_DARK = new Color(15, 118, 110);    // #0f766e
    private static final Color LIGHT_GRAY = new Color(245, 247, 250);

    public byte[] generateCustomerBillPdf(Bill bill) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Store Header Table
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);

            PdfPCell cellTitle = new PdfPCell(new Phrase("✚ " + storeName,
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, TEAL_DARK)));
            cellTitle.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellTitle.setBorder(Rectangle.NO_BORDER);
            headerTable.addCell(cellTitle);

            PdfPCell cellSub = new PdfPCell(new Phrase(storeAddress + "\nMobile: " + storePhone + " | D.L. No.: " + storeDlNo,
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY)));
            cellSub.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellSub.setBorder(Rectangle.NO_BORDER);
            cellSub.setPaddingBottom(12);
            headerTable.addCell(cellSub);

            document.add(headerTable);

            // Divider Line
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lineCell = new PdfPCell();
            lineCell.setBackgroundColor(TEAL_PRIMARY);
            lineCell.setFixedHeight(2f);
            lineCell.setBorder(Rectangle.NO_BORDER);
            line.addCell(lineCell);
            document.add(line);

            // Invoice Title & Meta Info
            Paragraph pInvoice = new Paragraph("TAX INVOICE / CASH MEMO",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, TEAL_DARK));
            pInvoice.setAlignment(Element.ALIGN_CENTER);
            pInvoice.setSpacingBefore(8);
            pInvoice.setSpacingAfter(10);
            document.add(pInvoice);

            // Details Table (2 columns)
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 1});

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");
            String billTimeStr = bill.getBillDate() != null ? bill.getBillDate().format(formatter) : "";

            String custMobStr = (bill.getCustomerMobile() != null && !bill.getCustomerMobile().isBlank())
                    ? "\nCustomer Mobile: " + bill.getCustomerMobile() : "";

            PdfPCell c1 = new PdfPCell(new Phrase(
                    "Bill No: " + bill.getBillNumber() + "\n" +
                    "Customer: " + bill.getCustomerName() + custMobStr + "\n" +
                    "Doctor: " + (bill.getDoctorName() != null && !bill.getDoctorName().isBlank() ? bill.getDoctorName() : "Self"),
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK)));
            c1.setBorder(Rectangle.NO_BORDER);
            c1.setPadding(4);

            PdfPCell c2 = new PdfPCell(new Phrase(
                    "Date & Time: " + billTimeStr + "\n" +
                    "Payment Mode: " + (bill.getPaymentMode() != null ? bill.getPaymentMode() : "Cash") + "\n" +
                    "Status: PAID (Confirmed)",
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK)));
            c2.setBorder(Rectangle.NO_BORDER);
            c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
            c2.setPadding(4);

            infoTable.addCell(c1);
            infoTable.addCell(c2);
            infoTable.setSpacingAfter(15);
            document.add(infoTable);

            // Items Table
            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{0.6f, 3.2f, 1.2f, 1.2f, 1f, 1.2f, 1.4f});

            String[] headers = {"#", "Medicine Description", "Batch", "Expiry", "Qty", "Rate (₹)", "Total (₹)"};
            for (String h : headers) {
                PdfPCell hc = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
                hc.setBackgroundColor(TEAL_PRIMARY);
                hc.setHorizontalAlignment(Element.ALIGN_CENTER);
                hc.setPadding(6);
                table.addCell(hc);
            }

            int count = 1;
            for (BillItem item : bill.getItems()) {
                Color rowBg = (count % 2 == 0) ? LIGHT_GRAY : Color.WHITE;

                PdfPCell cellNo = new PdfPCell(new Phrase(String.valueOf(count++), FontFactory.getFont(FontFactory.HELVETICA, 9)));
                cellNo.setBackgroundColor(rowBg);
                cellNo.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellNo.setPadding(5);
                table.addCell(cellNo);

                PdfPCell cellName = new PdfPCell(new Phrase(item.getMedicineName(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
                cellName.setBackgroundColor(rowBg);
                cellName.setPadding(5);
                table.addCell(cellName);

                PdfPCell cellBatch = new PdfPCell(new Phrase(item.getBatchNumber(), FontFactory.getFont(FontFactory.HELVETICA, 9)));
                cellBatch.setBackgroundColor(rowBg);
                cellBatch.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellBatch.setPadding(5);
                table.addCell(cellBatch);

                PdfPCell cellExp = new PdfPCell(new Phrase(item.getExpiryDate(), FontFactory.getFont(FontFactory.HELVETICA, 9)));
                cellExp.setBackgroundColor(rowBg);
                cellExp.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellExp.setPadding(5);
                table.addCell(cellExp);

                PdfPCell cellQty = new PdfPCell(new Phrase(String.valueOf(item.getQuantity()), FontFactory.getFont(FontFactory.HELVETICA, 9)));
                cellQty.setBackgroundColor(rowBg);
                cellQty.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellQty.setPadding(5);
                table.addCell(cellQty);

                PdfPCell cellRate = new PdfPCell(new Phrase(String.format("%.2f", item.getUnitPrice()), FontFactory.getFont(FontFactory.HELVETICA, 9)));
                cellRate.setBackgroundColor(rowBg);
                cellRate.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellRate.setPadding(5);
                table.addCell(cellRate);

                PdfPCell cellTot = new PdfPCell(new Phrase(String.format("%.2f", item.getTotalPrice()), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
                cellTot.setBackgroundColor(rowBg);
                cellTot.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellTot.setPadding(5);
                table.addCell(cellTot);
            }

            // Total Row
            PdfPCell cellTotLabel = new PdfPCell(new Phrase("GRAND TOTAL:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
            cellTotLabel.setColspan(6);
            cellTotLabel.setBackgroundColor(TEAL_DARK);
            cellTotLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellTotLabel.setPadding(6);
            table.addCell(cellTotLabel);

            PdfPCell cellGrandTotal = new PdfPCell(new Phrase("₹ " + String.format("%.2f", bill.getTotalAmount()),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
            cellGrandTotal.setBackgroundColor(TEAL_DARK);
            cellGrandTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellGrandTotal.setPadding(6);
            table.addCell(cellGrandTotal);

            table.setSpacingAfter(20);
            document.add(table);

            // Footer note & Signatures
            PdfPTable footerTable = new PdfPTable(2);
            footerTable.setWidthPercentage(100);
            footerTable.setWidths(new float[]{1.5f, 1f});

            PdfPCell tcCell = new PdfPCell(new Phrase(
                    "Terms & Conditions:\n" +
                    "1. Goods once sold will not be taken back without original bill.\n" +
                    "2. Keep medicines away from direct sunlight & children.\n" +
                    "3. Thank you for visiting New Ekvira Medical!",
                    FontFactory.getFont(FontFactory.HELVETICA, 8, Color.DARK_GRAY)));
            tcCell.setBorder(Rectangle.NO_BORDER);

            PdfPCell signCell = new PdfPCell(new Phrase(
                    "\n\n__________________________\nAuthorized Pharmacist Signature\nNew Ekvira Medical Stores",
                    FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK)));
            signCell.setBorder(Rectangle.NO_BORDER);
            signCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

            footerTable.addCell(tcCell);
            footerTable.addCell(signCell);
            document.add(footerTable);

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out.toByteArray();
    }

    public byte[] generateSalaryReceiptPdf(SalaryRecord record) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Store Header Table
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);

            PdfPCell cellTitle = new PdfPCell(new Phrase("✚ " + storeName,
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, TEAL_DARK)));
            cellTitle.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellTitle.setBorder(Rectangle.NO_BORDER);
            headerTable.addCell(cellTitle);

            PdfPCell cellSub = new PdfPCell(new Phrase(storeAddress + "\nMobile: " + storePhone,
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY)));
            cellSub.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellSub.setBorder(Rectangle.NO_BORDER);
            cellSub.setPaddingBottom(10);
            headerTable.addCell(cellSub);

            document.add(headerTable);

            // Divider Line
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lineCell = new PdfPCell();
            lineCell.setBackgroundColor(TEAL_PRIMARY);
            lineCell.setFixedHeight(2f);
            lineCell.setBorder(Rectangle.NO_BORDER);
            line.addCell(lineCell);
            document.add(line);

            // Receipt Title
            Paragraph pTitle = new Paragraph("MONTHLY SALARY SLIP / PAYMENT RECEIPT",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, TEAL_DARK));
            pTitle.setAlignment(Element.ALIGN_CENTER);
            pTitle.setSpacingBefore(10);
            pTitle.setSpacingAfter(15);
            document.add(pTitle);

            // Employee & Month Details
            PdfPTable empTable = new PdfPTable(2);
            empTable.setWidthPercentage(100);
            empTable.setWidths(new float[]{1, 1});

            PdfPCell e1 = new PdfPCell(new Phrase(
                    "Employee Name: " + record.getEmployee().getName() + "\n" +
                    "Mobile: " + record.getEmployee().getMobile() + "\n" +
                    "Address: " + record.getEmployee().getAddress(),
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK)));
            e1.setBorder(Rectangle.NO_BORDER);

            PdfPCell e2 = new PdfPCell(new Phrase(
                    "Salary Month: " + record.getMonth() + "\n" +
                    "Joining Date: " + record.getEmployee().getJoiningDate() + "\n" +
                    "Status: " + record.getStatus() + (record.getPaidDate() != null ? " (" + record.getPaidDate() + ")" : "") + "\n" +
                    "Payment Mode: " + (record.getPaymentMode() != null ? record.getPaymentMode() : "Pending"),
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK)));
            e2.setBorder(Rectangle.NO_BORDER);
            e2.setHorizontalAlignment(Element.ALIGN_RIGHT);

            empTable.addCell(e1);
            empTable.addCell(e2);
            empTable.setSpacingAfter(15);
            document.add(empTable);

            // Attendance & Salary Breakup Table
            PdfPTable calcTable = new PdfPTable(2);
            calcTable.setWidthPercentage(100);
            calcTable.setWidths(new float[]{2.5f, 1.5f});

            addSalaryRow(calcTable, "Total Days in Month:", String.valueOf(record.getWorkingDays()), false);
            addSalaryRow(calcTable, "Days Present (QR Attendance):", String.valueOf(record.getPresentDays()), false);
            addSalaryRow(calcTable, "Days Absent:", String.valueOf(record.getAbsentDays()), false);
            addSalaryRow(calcTable, "Base Monthly Salary:", "₹ " + String.format("%.2f", record.getTotalSalary()), false);
            addSalaryRow(calcTable, "Per Day Salary Rate:", "₹ " + String.format("%.2f", record.getPerDaySalary()), false);
            addSalaryRow(calcTable, "Absent Cut (" + record.getAbsentDays() + " day(s)):", "- ₹ " + String.format("%.2f", record.getSalaryCut()), false);
            addSalaryRow(calcTable, "NET PAYABLE SALARY:", "₹ " + String.format("%.2f", record.getNetSalary()), true);

            calcTable.setSpacingAfter(30);
            document.add(calcTable);

            // Signatures
            PdfPTable signTable = new PdfPTable(2);
            signTable.setWidthPercentage(100);

            PdfPCell s1 = new PdfPCell(new Phrase("\n\n_______________________\nEmployee Signature",
                    FontFactory.getFont(FontFactory.HELVETICA, 9)));
            s1.setBorder(Rectangle.NO_BORDER);

            PdfPCell s2 = new PdfPCell(new Phrase("\n\n_______________________\nProprietor Signature\nNew Ekvira Medical Stores",
                    FontFactory.getFont(FontFactory.HELVETICA, 9)));
            s2.setBorder(Rectangle.NO_BORDER);
            s2.setHorizontalAlignment(Element.ALIGN_RIGHT);

            signTable.addCell(s1);
            signTable.addCell(s2);
            document.add(signTable);

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out.toByteArray();
    }

    private void addSalaryRow(PdfPTable table, String label, String value, boolean isTotal) {
        Font fontLabel = isTotal ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE) : FontFactory.getFont(FontFactory.HELVETICA, 10);
        Font fontVal = isTotal ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE) : FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

        PdfPCell cLabel = new PdfPCell(new Phrase(label, fontLabel));
        PdfPCell cVal = new PdfPCell(new Phrase(value, fontVal));

        if (isTotal) {
            cLabel.setBackgroundColor(TEAL_DARK);
            cVal.setBackgroundColor(TEAL_DARK);
        } else {
            cLabel.setBackgroundColor(LIGHT_GRAY);
            cVal.setBackgroundColor(LIGHT_GRAY);
        }

        cLabel.setPadding(7);
        cVal.setPadding(7);
        cVal.setHorizontalAlignment(Element.ALIGN_RIGHT);

        table.addCell(cLabel);
        table.addCell(cVal);
    }

    public byte[] generateMonthlyBillsSummaryPdf(List<Bill> bills, YearMonth yearMonth) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Store Header
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);

            PdfPCell cellTitle = new PdfPCell(new Phrase("✚ " + storeName,
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, TEAL_DARK)));
            cellTitle.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellTitle.setBorder(Rectangle.NO_BORDER);
            headerTable.addCell(cellTitle);

            PdfPCell cellSub = new PdfPCell(new Phrase(storeAddress + " | Mobile: " + storePhone + " | D.L. No.: " + storeDlNo,
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY)));
            cellSub.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellSub.setBorder(Rectangle.NO_BORDER);
            cellSub.setPaddingBottom(10);
            headerTable.addCell(cellSub);

            document.add(headerTable);

            // Divider Line
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lineCell = new PdfPCell();
            lineCell.setBackgroundColor(TEAL_PRIMARY);
            lineCell.setFixedHeight(2.5f);
            lineCell.setBorder(Rectangle.NO_BORDER);
            line.addCell(lineCell);
            document.add(line);

            String monthStr = (yearMonth != null) ? yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")) : "All Records";
            Paragraph pReportTitle = new Paragraph("MONTHLY CUSTOMER BILLING HISTORY & SALES REPORT — " + monthStr.toUpperCase(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, TEAL_DARK));
            pReportTitle.setAlignment(Element.ALIGN_CENTER);
            pReportTitle.setSpacingBefore(10);
            pReportTitle.setSpacingAfter(12);
            document.add(pReportTitle);

            // Summary Stats Calculation
            double totalRevenue = 0.0;
            int totalItemsCount = 0;
            double cashRevenue = 0.0;
            double onlineRevenue = 0.0;
            int billCount = (bills != null) ? bills.size() : 0;

            if (bills != null) {
                for (Bill b : bills) {
                    double amt = b.getTotalAmount() != null ? b.getTotalAmount() : 0.0;
                    totalRevenue += amt;
                    if (b.getItems() != null) totalItemsCount += b.getItems().size();
                    if ("Cash".equalsIgnoreCase(b.getPaymentMode())) {
                        cashRevenue += amt;
                    } else {
                        onlineRevenue += amt;
                    }
                }
            }

            // Summary Info Boxes Table
            PdfPTable statsTable = new PdfPTable(4);
            statsTable.setWidthPercentage(100);
            statsTable.setSpacingAfter(14);
            statsTable.setWidths(new float[]{1, 1, 1, 1});

            addStatBox(statsTable, "Total Bills Issued", String.valueOf(billCount), TEAL_PRIMARY);
            addStatBox(statsTable, "Total Monthly Turnover", "₹ " + String.format("%.2f", totalRevenue), new Color(16, 185, 129));
            addStatBox(statsTable, "Cash Collections", "₹ " + String.format("%.2f", cashRevenue), new Color(59, 130, 246));
            addStatBox(statsTable, "Online / UPI", "₹ " + String.format("%.2f", onlineRevenue), new Color(139, 92, 246));

            document.add(statsTable);

            // Detailed Bills Table
            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{0.8f, 2.2f, 2.0f, 2.2f, 1.8f, 1.3f, 1.0f, 1.6f});

            String[] headers = {"#", "Bill Number", "Date & Time", "Customer Name", "Customer Mobile", "Payment Mode", "Items", "Amount (₹)"};
            for (String h : headers) {
                PdfPCell th = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
                th.setBackgroundColor(TEAL_PRIMARY);
                th.setPadding(6);
                th.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(th);
            }

            if (bills == null || bills.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("No billing records found for " + monthStr, FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY)));
                emptyCell.setColspan(8);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                emptyCell.setPadding(18);
                table.addCell(emptyCell);
            } else {
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");
                int index = 1;
                for (Bill b : bills) {
                    PdfPCell cIdx = new PdfPCell(new Phrase(String.valueOf(index++), FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    cIdx.setHorizontalAlignment(Element.ALIGN_CENTER);

                    PdfPCell cNo = new PdfPCell(new Phrase(b.getBillNumber(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f)));
                    String dtStr = b.getBillDate() != null ? b.getBillDate().format(dtf) : "--";
                    PdfPCell cDate = new PdfPCell(new Phrase(dtStr, FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));

                    PdfPCell cCust = new PdfPCell(new Phrase(b.getCustomerName() != null ? b.getCustomerName() : "Walk-in", FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    PdfPCell cMob = new PdfPCell(new Phrase(b.getCustomerMobile() != null && !b.getCustomerMobile().isBlank() ? b.getCustomerMobile() : "--", FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    PdfPCell cPay = new PdfPCell(new Phrase(b.getPaymentMode() != null ? b.getPaymentMode() : "Cash", FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    cPay.setHorizontalAlignment(Element.ALIGN_CENTER);

                    int itemsCnt = (b.getItems() != null) ? b.getItems().size() : 0;
                    PdfPCell cItems = new PdfPCell(new Phrase(String.valueOf(itemsCnt), FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    cItems.setHorizontalAlignment(Element.ALIGN_CENTER);

                    PdfPCell cAmt = new PdfPCell(new Phrase("₹ " + String.format("%.2f", b.getTotalAmount()), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f)));
                    cAmt.setHorizontalAlignment(Element.ALIGN_RIGHT);

                    PdfPCell[] rowCells = {cIdx, cNo, cDate, cCust, cMob, cPay, cItems, cAmt};
                    for (PdfPCell cell : rowCells) {
                        cell.setPadding(5);
                        cell.setBackgroundColor(index % 2 == 0 ? LIGHT_GRAY : Color.WHITE);
                        table.addCell(cell);
                    }
                }

                // Grand Total Row
                PdfPCell totLabel = new PdfPCell(new Phrase("MONTHLY GRAND TOTAL:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE)));
                totLabel.setColspan(7);
                totLabel.setBackgroundColor(TEAL_DARK);
                totLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totLabel.setPadding(6);
                table.addCell(totLabel);

                PdfPCell totVal = new PdfPCell(new Phrase("₹ " + String.format("%.2f", totalRevenue), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE)));
                totVal.setBackgroundColor(TEAL_DARK);
                totVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totVal.setPadding(6);
                table.addCell(totVal);
            }

            table.setSpacingAfter(18);
            document.add(table);

            // Footer
            PdfPTable footer = new PdfPTable(2);
            footer.setWidthPercentage(100);
            PdfPCell f1 = new PdfPCell(new Phrase("Generated on: " + DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a").format(java.time.LocalDateTime.now()) + "\nOfficial Audit Copy — New Ekvira Medical Chopda", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY)));
            f1.setBorder(Rectangle.NO_BORDER);

            PdfPCell f2 = new PdfPCell(new Phrase("\n______________________________\nAuthorized Signatory / Admin\nNew Ekvira Medical Chopda", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK)));
            f2.setBorder(Rectangle.NO_BORDER);
            f2.setHorizontalAlignment(Element.ALIGN_RIGHT);

            footer.addCell(f1);
            footer.addCell(f2);
            document.add(footer);

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out.toByteArray();
    }

    public byte[] generateAgencyBillingLedgerPdf(List<AgencyBill> bills, String reportTitle, Agency specificAgency) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Store Header
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);

            PdfPCell cellTitle = new PdfPCell(new Phrase("✚ " + storeName,
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, TEAL_DARK)));
            cellTitle.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellTitle.setBorder(Rectangle.NO_BORDER);
            headerTable.addCell(cellTitle);

            PdfPCell cellSub = new PdfPCell(new Phrase(storeAddress + " | Mobile: " + storePhone + " | D.L. No.: " + storeDlNo,
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY)));
            cellSub.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellSub.setBorder(Rectangle.NO_BORDER);
            cellSub.setPaddingBottom(10);
            headerTable.addCell(cellSub);

            document.add(headerTable);

            // Divider Line
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lineCell = new PdfPCell();
            lineCell.setBackgroundColor(TEAL_PRIMARY);
            lineCell.setFixedHeight(2.5f);
            lineCell.setBorder(Rectangle.NO_BORDER);
            line.addCell(lineCell);
            document.add(line);

            String title = (reportTitle != null && !reportTitle.isBlank()) ? reportTitle : "AGENCY BILLING HISTORY & LEDGER";
            Paragraph pTitle = new Paragraph(title.toUpperCase(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, TEAL_DARK));
            pTitle.setAlignment(Element.ALIGN_CENTER);
            pTitle.setSpacingBefore(10);
            pTitle.setSpacingAfter(10);
            document.add(pTitle);

            // If specific agency, show Agency Info Card
            if (specificAgency != null) {
                PdfPTable agencyInfo = new PdfPTable(2);
                agencyInfo.setWidthPercentage(100);
                agencyInfo.setSpacingAfter(12);

                String left = "Agency: " + specificAgency.getAgencyName() + "\n" +
                              "Location: " + specificAgency.getCity() + ", " + specificAgency.getDistrict() + "\n" +
                              "Agency Mobile: " + specificAgency.getMobileNumber();
                String right = "Agent Name: " + (specificAgency.getAgentName() != null ? specificAgency.getAgentName() : "--") + "\n" +
                               "Agent Mobile: " + (specificAgency.getAgentMobile() != null ? specificAgency.getAgentMobile() : "--") + "\n" +
                               "Email: " + (specificAgency.getEmailId() != null ? specificAgency.getEmailId() : "--");

                PdfPCell cLeft = new PdfPCell(new Phrase(left, FontFactory.getFont(FontFactory.HELVETICA, 9.5f)));
                cLeft.setBackgroundColor(LIGHT_GRAY);
                cLeft.setPadding(8);
                cLeft.setBorderColor(new Color(229, 231, 235));

                PdfPCell cRight = new PdfPCell(new Phrase(right, FontFactory.getFont(FontFactory.HELVETICA, 9.5f)));
                cRight.setBackgroundColor(LIGHT_GRAY);
                cRight.setPadding(8);
                cRight.setBorderColor(new Color(229, 231, 235));

                agencyInfo.addCell(cLeft);
                agencyInfo.addCell(cRight);
                document.add(agencyInfo);
            }

            // Calculate totals
            double totalInvoiced = 0.0;
            double totalPaid = 0.0;
            double totalPending = 0.0;
            int totalBills = (bills != null) ? bills.size() : 0;
            int paidCount = 0;
            int pendingCount = 0;

            if (bills != null) {
                for (AgencyBill b : bills) {
                    double amt = b.getAmount() != null ? b.getAmount() : 0.0;
                    totalInvoiced += amt;
                    boolean isPaid = b.getStatus() != null && b.getStatus().startsWith("Paid");
                    if (isPaid) {
                        totalPaid += amt;
                        paidCount++;
                    } else {
                        totalPending += amt;
                        pendingCount++;
                    }
                }
            }

            // Stats Cards
            PdfPTable statsTable = new PdfPTable(4);
            statsTable.setWidthPercentage(100);
            statsTable.setSpacingAfter(14);
            statsTable.setWidths(new float[]{1, 1, 1, 1});

            addStatBox(statsTable, "Total Bills", String.valueOf(totalBills) + " Bills", TEAL_PRIMARY);
            addStatBox(statsTable, "Total Invoiced Amount", "₹ " + String.format("%.2f", totalInvoiced), new Color(59, 130, 246));
            addStatBox(statsTable, "Paid Amount (" + paidCount + ")", "₹ " + String.format("%.2f", totalPaid), new Color(16, 185, 129));
            addStatBox(statsTable, "Pending Due (" + pendingCount + ")", "₹ " + String.format("%.2f", totalPending), new Color(239, 68, 68));

            document.add(statsTable);

            // Ledger Table
            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{0.8f, 2.0f, 2.5f, 1.8f, 1.8f, 1.8f, 1.8f, 1.8f});

            String[] cols = {"#", "Bill Number", "Agency Name", "Bill Date", "Due Date", "Bill Amount (₹)", "Status", "Paid Date"};
            for (String col : cols) {
                PdfPCell th = new PdfPCell(new Phrase(col, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
                th.setBackgroundColor(TEAL_PRIMARY);
                th.setPadding(6);
                th.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(th);
            }

            if (bills == null || bills.isEmpty()) {
                PdfPCell empty = new PdfPCell(new Phrase("No agency bills registered.", FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY)));
                empty.setColspan(8);
                empty.setHorizontalAlignment(Element.ALIGN_CENTER);
                empty.setPadding(18);
                table.addCell(empty);
            } else {
                int idx = 1;
                for (AgencyBill b : bills) {
                    boolean isPaid = b.getStatus() != null && b.getStatus().startsWith("Paid");

                    PdfPCell cIdx = new PdfPCell(new Phrase(String.valueOf(idx++), FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    cIdx.setHorizontalAlignment(Element.ALIGN_CENTER);

                    PdfPCell cNo = new PdfPCell(new Phrase(b.getBillNumber(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f)));
                    PdfPCell cAg = new PdfPCell(new Phrase(b.getAgency() != null ? b.getAgency().getAgencyName() : "--", FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    PdfPCell cBDate = new PdfPCell(new Phrase(b.getBillDate() != null ? b.getBillDate() : "--", FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    PdfPCell cDDate = new PdfPCell(new Phrase(b.getDueDate() != null ? b.getDueDate() : "--", FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));

                    PdfPCell cAmt = new PdfPCell(new Phrase("₹ " + String.format("%.2f", b.getAmount()), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f)));
                    cAmt.setHorizontalAlignment(Element.ALIGN_RIGHT);

                    PdfPCell cStatus = new PdfPCell(new Phrase(isPaid ? "PAID" : "PENDING", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, isPaid ? new Color(16, 185, 129) : new Color(239, 68, 68))));
                    cStatus.setHorizontalAlignment(Element.ALIGN_CENTER);

                    PdfPCell cPaidDt = new PdfPCell(new Phrase(b.getPaidDate() != null && !b.getPaidDate().isBlank() ? b.getPaidDate() : "--", FontFactory.getFont(FontFactory.HELVETICA, 8.5f)));
                    cPaidDt.setHorizontalAlignment(Element.ALIGN_CENTER);

                    PdfPCell[] rCells = {cIdx, cNo, cAg, cBDate, cDDate, cAmt, cStatus, cPaidDt};
                    for (PdfPCell cell : rCells) {
                        cell.setPadding(5);
                        cell.setBackgroundColor(idx % 2 == 0 ? LIGHT_GRAY : Color.WHITE);
                        table.addCell(cell);
                    }
                }

                // Summary Row
                PdfPCell totLabel = new PdfPCell(new Phrase("TOTAL BILLING AMOUNT:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE)));
                totLabel.setColspan(5);
                totLabel.setBackgroundColor(TEAL_DARK);
                totLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totLabel.setPadding(6);
                table.addCell(totLabel);

                PdfPCell totVal = new PdfPCell(new Phrase("₹ " + String.format("%.2f", totalInvoiced), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE)));
                totVal.setBackgroundColor(TEAL_DARK);
                totVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totVal.setPadding(6);
                table.addCell(totVal);

                PdfPCell totPaidVal = new PdfPCell(new Phrase("Paid: ₹ " + String.format("%.2f", totalPaid), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.WHITE)));
                totPaidVal.setColspan(2);
                totPaidVal.setBackgroundColor(TEAL_DARK);
                totPaidVal.setHorizontalAlignment(Element.ALIGN_CENTER);
                totPaidVal.setPadding(6);
                table.addCell(totPaidVal);
            }

            table.setSpacingAfter(18);
            document.add(table);

            // Footer
            PdfPTable footer = new PdfPTable(2);
            footer.setWidthPercentage(100);
            PdfPCell f1 = new PdfPCell(new Phrase("Generated on: " + DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a").format(java.time.LocalDateTime.now()) + "\nAdmin Audit Ledger — New Ekvira Medical Chopda", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY)));
            f1.setBorder(Rectangle.NO_BORDER);

            PdfPCell f2 = new PdfPCell(new Phrase("\n______________________________\nAuthorized Signatory / Admin\nNew Ekvira Medical Chopda", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK)));
            f2.setBorder(Rectangle.NO_BORDER);
            f2.setHorizontalAlignment(Element.ALIGN_RIGHT);

            footer.addCell(f1);
            footer.addCell(f2);
            document.add(footer);

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out.toByteArray();
    }

    private void addStatBox(PdfPTable table, String label, String value, Color color) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(new Color(248, 250, 252));
        cell.setBorderColor(new Color(226, 232, 240));
        cell.setPadding(8);

        Paragraph p1 = new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA, 8.5f, Color.DARK_GRAY));
        Paragraph p2 = new Paragraph(value, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, color));
        p2.setSpacingBefore(3);

        cell.addElement(p1);
        cell.addElement(p2);
        table.addCell(cell);
    }
}

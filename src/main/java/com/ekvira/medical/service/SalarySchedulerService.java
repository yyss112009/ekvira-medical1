package com.ekvira.medical.service;

import com.ekvira.medical.model.Employee;
import com.ekvira.medical.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SalarySchedulerService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SalaryService salaryService;

    @Autowired
    private BillingService billingService;

    // Runs at 01:00 AM on the 1st day of every month to generate and archive previous month's consolidated customer billing PDF
    @Scheduled(cron = "0 0 1 1 * ?")
    public void generateMonthlyBillingHistoryPdfAutomatically() {
        LocalDate prevMonthDate = LocalDate.now().minusMonths(1);
        int year = prevMonthDate.getYear();
        int month = prevMonthDate.getMonthValue();
        try {
            byte[] pdfBytes = billingService.getMonthlyBillsPdf(year, month);
            System.out.println("Auto-generated Monthly Billing History PDF for " + month + "/" + year + " (Size: " + (pdfBytes != null ? pdfBytes.length : 0) + " bytes)");
        } catch (Exception e) {
            System.err.println("Error generating monthly billing PDF: " + e.getMessage());
        }
    }

    // Runs at 02:00 AM on the 2nd day of every month
    @Scheduled(cron = "0 0 2 2 * ?")
    public void generateMonthlySalaryReceiptsAutomatically() {
        LocalDate prevMonthDate = LocalDate.now().minusMonths(1);
        int year = prevMonthDate.getYear();
        int month = prevMonthDate.getMonthValue();

        List<Employee> employees = employeeRepository.findAll();
        for (Employee emp : employees) {
            try {
                salaryService.calculateMonthlySalary(emp.getId(), year, month);
                System.out.println("Auto-generated salary for " + emp.getName() + " for " + month + "/" + year);
            } catch (Exception e) {
                System.err.println("Error generating salary for employee: " + emp.getId() + " - " + e.getMessage());
            }
        }
    }

    public void triggerManualCalculation(int year, int month) {
        List<Employee> employees = employeeRepository.findAll();
        for (Employee emp : employees) {
            salaryService.calculateMonthlySalary(emp.getId(), year, month);
        }
    }
}

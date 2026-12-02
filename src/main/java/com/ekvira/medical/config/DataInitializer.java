package com.ekvira.medical.config;

import com.ekvira.medical.model.*;
import com.ekvira.medical.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private com.ekvira.medical.service.StockService stockService;

    @Autowired
    private AgencyRepository agencyRepository;

    @Autowired
    private AgencyBillRepository agencyBillRepository;

    @Autowired
    private ShortListItemRepository shortListItemRepository;

    @Autowired
    private BorrowingRepository borrowingRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private SalaryRecordRepository salaryRecordRepository;

    @Autowired
    private LicenceRepository licenceRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Ensure upload directory exists
        File uploadFolder = new File("uploads");
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        // 1. Initialize Admin User
        User admin = userRepository.findByUsername("admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("admin");
            u.setPassword(passwordEncoder.encode("admin123"));
            u.setFullName("Yogesh Gokul Chitte (Admin)");
            u.setRole("ROLE_ADMIN");
            u.setProfilePhoto("/images/default-avatar.svg");
            return userRepository.save(u);
        });

        // 2. Initialize Demo Employee
        User empUser = userRepository.findByUsername("yogesh").orElseGet(() -> {
            User u = new User();
            u.setUsername("yogesh");
            u.setPassword(passwordEncoder.encode("yogesh123"));
            u.setFullName("Yogesh Chitte");
            u.setRole("ROLE_EMPLOYEE");
            u.setProfilePhoto("/images/default-avatar.svg");
            return userRepository.save(u);
        });

        Employee employee = employeeRepository.findByUserId(empUser.getId()).orElseGet(() -> {
            Employee emp = new Employee();
            emp.setUser(empUser);
            emp.setName("Yogesh Gokul Chitte");
            emp.setAddress("Station Road, Chopda, Jalgaon");
            emp.setMobile("9876543210");
            emp.setEmail("yogesh.chitte@gmail.com");
            emp.setMonthlySalary(12000.0);
            emp.setJoiningDate("01/01/2025");
            emp.setPhotoPath("/images/default-avatar.svg");
            return employeeRepository.save(emp);
        });

        // 3. Initialize Stock if empty
        if (stockRepository.count() == 0) {
            List<Stock> demoStocks = Arrays.asList(
                new Stock("Paracetamol 500", "B101", "12/2027", 120, 20.0),
                new Stock("Paracip 650", "B207", "08/2027", 3, 32.0),
                new Stock("Parafast Syrup", "S330", "05/2027", 40, 65.0),
                new Stock("Para Kids Drop", "K412", "03/2027", 25, 48.0),
                new Stock("Cetirizine 10mg", "C902", "09/2027", 6, 25.0),
                new Stock("Amoxicillin 500", "A551", "11/2026", 85, 95.0),
                new Stock("Azithromycin 500", "AZ10", "04/2027", 2, 115.0),
                new Stock("Pantocid 40", "P773", "01/2028", 150, 110.0),
                new Stock("Dolo 650", "DL44", "10/2027", 90, 31.0),
                new Stock("Cough Syrup Honitus", "H119", "07/2027", 30, 95.0),
                new Stock("Glucose Bottle 500ml", "G008", "06/2028", 45, 55.0),
                new Stock("Diclofenac Gel", "DG14", "02/2027", 18, 75.0)
            );
            stockRepository.saveAll(demoStocks);
            stockService.syncAllLowStockToShortList();
        }

        // 4. Initialize Agencies & Bills if empty
        if (agencyRepository.count() == 0) {
            Agency a1 = new Agency("A Agency Pharma", "Jalgaon", "Jalgaon", "9822011223", "aagency@gmail.com", "Ramesh Patil", "9423011223");
            Agency a2 = new Agency("Shree Ganesh Medico", "Chopda", "Jalgaon", "9890123456", "sgmedico@gmail.com", "Suresh Jain", "9890987654");
            Agency a3 = new Agency("Maharashtra Medical Suppliers", "Dhule", "Dhule", "9765432100", "mahmed@gmail.com", "Pravin Pawar", "9850123456");

            agencyRepository.saveAll(Arrays.asList(a1, a2, a3));

            AgencyBill b1 = new AgencyBill(a1, "A-101", 25000.0, "20/10/2026", "05/11/2026");
            AgencyBill b2 = new AgencyBill(a1, "A-102", 18000.0, "02/10/2026", "17/10/2026");
            b2.setStatus("Paid 15/10");
            b2.setPaidDate("15/10/2026");

            AgencyBill b3 = new AgencyBill(a1, "A-103", 9500.0, "25/09/2026", "10/10/2026");
            b3.setStatus("Paid 08/10");
            b3.setPaidDate("08/10/2026");

            AgencyBill b4 = new AgencyBill(a2, "SG-501", 12400.0, "18/10/2026", "02/11/2026");
            AgencyBill b5 = new AgencyBill(a3, "MM-889", 31500.0, "15/10/2026", "30/10/2026");

            agencyBillRepository.saveAll(Arrays.asList(b1, b2, b3, b4, b5));
        }

        // 5. Initialize Short List if empty
        if (shortListItemRepository.count() == 0) {
            List<ShortListItem> list = Arrays.asList(
                new ShortListItem("Cetirizine", "Tablet", 100),
                new ShortListItem("Cough Syrup", "Syrup", 30),
                new ShortListItem("Glucose Bottle", "General item", 20),
                new ShortListItem("Paracip 650", "Generic medicine", 50)
            );
            shortListItemRepository.saveAll(list);
        }

        // 6. Initialize Borrowings if empty
        if (borrowingRepository.count() == 0) {
            List<Borrowing> borrowings = Arrays.asList(
                new Borrowing("Customer A", 450.0, "Chopda", "9890112233"),
                new Borrowing("Bapu Patil", 820.0, "Hingone, Chopda", "9422001122"),
                new Borrowing("Vikas Chaudhari", 310.0, "Station Road, Chopda", "9881122334")
            );
            borrowingRepository.saveAll(borrowings);
        }

        // 7. Initialize Licence if empty
        if (licenceRepository.count() == 0) {
            Licence lic = new Licence("MH-JZ2-184523 / 184524", "01/01/2024", "31/12/2028", null);
            licenceRepository.save(lic);
        }

        // 8. Sample Attendance & Salary for demo
        // Seed ONLY past days (not today) so the employee must scan QR using camera to mark today's attendance
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        if (attendanceRepository.findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
                employee.getId(), monthStart, now).isEmpty()) {
            for (int i = 1; i < now.getDayOfMonth(); i++) {
                LocalDate d = now.withDayOfMonth(i);
                if (d.getDayOfWeek().getValue() != 7 &&
                        attendanceRepository.findByEmployeeIdAndAttendanceDate(employee.getId(), d).isEmpty()) {
                    attendanceRepository.save(new Attendance(employee, d, "PRESENT", LocalTime.of(9, 30)));
                }
            }
        }

        if (salaryRecordRepository.findByEmployeeId(employee.getId()).isEmpty()) {
            SalaryRecord rec = new SalaryRecord();
            rec.setEmployee(employee);
            rec.setMonth("October 2026");
            rec.setWorkingDays(31);
            rec.setPresentDays(30);
            rec.setAbsentDays(1);
            rec.setTotalSalary(12000.0);
            rec.setPerDaySalary(387.0);
            rec.setSalaryCut(387.0);
            rec.setNetSalary(11613.0);
            rec.setStatus("Pending");
            salaryRecordRepository.save(rec);
        }
    }
}

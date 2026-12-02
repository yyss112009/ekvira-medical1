package com.ekvira.medical.controller;

import com.ekvira.medical.model.Attendance;
import com.ekvira.medical.model.Employee;
import com.ekvira.medical.model.SalaryRecord;
import com.ekvira.medical.model.User;
import com.ekvira.medical.repository.EmployeeRepository;
import com.ekvira.medical.repository.UserRepository;
import com.ekvira.medical.service.AttendanceService;
import com.ekvira.medical.service.SalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/employees")
public class EmployeeApiController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private SalaryService salaryService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentEmployee(Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).build();
        }
        Optional<Employee> emp = employeeRepository.findByUserUsername(auth.getName());
        return emp.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(
            @RequestParam("name") String name,
            @RequestParam("address") String address,
            @RequestParam("mobile") String mobile,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam("monthlySalary") Double monthlySalary,
            @RequestParam("joiningDate") String joiningDate,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username '" + username + "' is already taken!"));
        }

        String photoPath = "/images/default-avatar.png";
        if (photo != null && !photo.isEmpty()) {
            try {
                String filename = "emp_" + System.currentTimeMillis() + "_" + photo.getOriginalFilename();
                Path targetLocation = Paths.get("uploads").resolve(filename);
                Files.copy(photo.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                photoPath = "/uploads/" + filename;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Create User Login Credentials
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(name.trim());
        user.setRole("ROLE_EMPLOYEE");
        user.setProfilePhoto(photoPath);
        user = userRepository.save(user);

        // Create Employee Profile
        Employee emp = new Employee();
        emp.setUser(user);
        emp.setName(name.trim());
        emp.setAddress(address.trim());
        emp.setMobile(mobile.trim());
        emp.setEmail(email != null ? email.trim() : "");
        emp.setMonthlySalary(monthlySalary);
        emp.setJoiningDate(joiningDate.trim());
        emp.setPhotoPath(photoPath);

        Employee saved = employeeRepository.save(emp);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Employee added successfully! Login credentials created.",
                "employee", saved
        ));
    }

    // QR Attendance Scan (Slide 15 & Public Scan)
    @PostMapping({"/attendance/scan", "/attendance/scan-public"})
    public ResponseEntity<?> scanQrAttendance(@RequestBody Map<String, String> payload, Authentication auth) {
        String qrToken = payload.get("qrToken");
        Long employeeId = null;

        // Try to parse employeeId from payload or from token URL
        if (payload.containsKey("employeeId") && payload.get("employeeId") != null && !payload.get("employeeId").isBlank()) {
            try {
                employeeId = Long.parseLong(payload.get("employeeId").trim());
            } catch (NumberFormatException ignored) {}
        }

        if (employeeId == null && qrToken != null) {
            // Check if token contains empId= or employeeId=
            if (qrToken.contains("empId=")) {
                try {
                    String part = qrToken.substring(qrToken.indexOf("empId=") + 6);
                    if (part.contains("&")) part = part.substring(0, part.indexOf("&"));
                    employeeId = Long.parseLong(part.trim());
                } catch (Exception ignored) {}
            } else if (qrToken.contains("employeeId=")) {
                try {
                    String part = qrToken.substring(qrToken.indexOf("employeeId=") + 11);
                    if (part.contains("&")) part = part.substring(0, part.indexOf("&"));
                    employeeId = Long.parseLong(part.trim());
                } catch (Exception ignored) {}
            } else if (qrToken.contains("EKVIRA-EMP-")) {
                try {
                    String part = qrToken.substring(qrToken.indexOf("EKVIRA-EMP-") + 11);
                    if (part.contains("-")) part = part.substring(0, part.indexOf("-"));
                    employeeId = Long.parseLong(part.trim());
                } catch (Exception ignored) {}
            }
        }

        if (employeeId == null && auth != null) {
            Optional<Employee> emp = employeeRepository.findByUserUsername(auth.getName());
            if (emp.isPresent()) {
                employeeId = emp.get().getId();
            }
        }

        if (employeeId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Employee not identified."));
        }

        try {
            Attendance attendance = attendanceService.markAttendanceWithQr(employeeId, qrToken);
            String timeStr = attendance.getScanTime() != null ? attendance.getScanTime().toString().substring(0, 5) : "";
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Today's Attendance marked successfully! (Status: PRESENT at " + timeStr + ")",
                    "attendance", attendance,
                    "scanTime", timeStr,
                    "employeeId", employeeId
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Check Today's Attendance Status (for Employee / Required status)
    @GetMapping("/attendance/today-status")
    public ResponseEntity<?> getTodayAttendanceStatus(
            @RequestParam(value = "employeeId", required = false) Long employeeId,
            Authentication auth) {

        Employee emp = null;
        if (employeeId != null) {
            emp = employeeRepository.findById(employeeId).orElse(null);
        } else if (auth != null) {
            emp = employeeRepository.findByUserUsername(auth.getName()).orElse(null);
        }

        if (emp == null) {
            return ResponseEntity.ok(Map.of("attendedToday", false, "status", "UNKNOWN", "required", true));
        }

        Optional<Attendance> todayAtt = attendanceService.getTodayAttendance(emp.getId());
        boolean attended = todayAtt.isPresent() && "PRESENT".equalsIgnoreCase(todayAtt.get().getStatus());

        Map<String, Object> resp = new HashMap<>();
        resp.put("employeeId", emp.getId());
        resp.put("employeeName", emp.getName());
        resp.put("attendedToday", attended);
        resp.put("status", attended ? "PRESENT" : "PENDING");
        resp.put("required", true);
        resp.put("date", LocalDate.now().toString());
        if (todayAtt.isPresent() && todayAtt.get().getScanTime() != null) {
            resp.put("scanTime", todayAtt.get().getScanTime().toString().substring(0, 5));
        } else {
            resp.put("scanTime", "");
        }

        return ResponseEntity.ok(resp);
    }

    // Admin View: All Employees Today Attendance Summary
    @GetMapping("/attendance/summary/today")
    public ResponseEntity<?> getTodayAttendanceSummary() {
        List<Employee> all = employeeRepository.findAll();
        LocalDate today = LocalDate.now();

        List<Map<String, Object>> list = new java.util.ArrayList<>();
        int presentCount = 0;

        for (Employee emp : all) {
            Optional<Attendance> att = attendanceService.getTodayAttendance(emp.getId());
            boolean isPresent = att.isPresent() && "PRESENT".equalsIgnoreCase(att.get().getStatus());
            if (isPresent) presentCount++;

            Map<String, Object> map = new HashMap<>();
            map.put("id", emp.getId());
            map.put("name", emp.getName());
            map.put("mobile", emp.getMobile());
            map.put("photoPath", emp.getPhotoPath());
            map.put("attendedToday", isPresent);
            map.put("status", isPresent ? "PRESENT" : "PENDING");
            map.put("scanTime", att.isPresent() && att.get().getScanTime() != null ? att.get().getScanTime().toString().substring(0, 5) : "");
            list.add(map);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("totalEmployees", all.size());
        resp.put("presentCount", presentCount);
        resp.put("pendingCount", all.size() - presentCount);
        resp.put("employees", list);
        resp.put("todayDate", today.toString());

        return ResponseEntity.ok(resp);
    }

    // Get QR Token Data for Employee (Slide 14 & 15: Admin clicks Employee -> QR)
    @GetMapping("/{employeeId}/attendance/qr-token")
    public ResponseEntity<?> getEmployeeAttendanceQrToken(@PathVariable Long employeeId) {
        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));

        Map<String, Object> resp = new HashMap<>();
        resp.put("employeeId", emp.getId());
        resp.put("employeeName", emp.getName());
        resp.put("mobile", emp.getMobile());
        resp.put("storeName", "New Ekvira Medical and General Stores, Chopda");
        resp.put("storeQrToken", AttendanceService.STORE_QR_TOKEN);
        resp.put("employeeQrToken", "EKVIRA-EMP-" + emp.getId() + "-ATTENDANCE-2026");
        resp.put("qrPayload", AttendanceService.STORE_QR_TOKEN);
        resp.put("scanUrlPath", "/attendance/scan-qr?empId=" + emp.getId() + "&token=" + AttendanceService.STORE_QR_TOKEN);
        resp.put("todayDate", LocalDate.now().toString());

        Optional<Attendance> todayAtt = attendanceService.getTodayAttendance(emp.getId());
        boolean attended = todayAtt.isPresent() && "PRESENT".equalsIgnoreCase(todayAtt.get().getStatus());
        resp.put("attendedToday", attended);
        resp.put("status", attended ? "PRESENT" : "PENDING");
        resp.put("scanTime", todayAtt.isPresent() && todayAtt.get().getScanTime() != null ? todayAtt.get().getScanTime().toString().substring(0, 5) : "");

        return ResponseEntity.ok(resp);
    }

    // Manual Mark Attendance (Admin)
    @PostMapping("/{employeeId}/attendance/manual")
    public ResponseEntity<?> markAttendanceManual(
            @PathVariable Long employeeId,
            @RequestBody Map<String, String> body) {
        String status = body.getOrDefault("status", "PRESENT");
        String dateStr = body.get("date");
        LocalDate date = (dateStr != null && !dateStr.isBlank()) ? LocalDate.parse(dateStr) : LocalDate.now();

        Attendance att = attendanceService.markAttendanceManual(employeeId, date, status);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Attendance marked manually as " + status + " for " + date,
                "attendance", att
        ));
    }

    // Monthly Calendar (Slide 15)
    @GetMapping("/{employeeId}/attendance/calendar")
    public ResponseEntity<?> getAttendanceCalendar(
            @PathVariable Long employeeId,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "month", required = false) Integer month) {

        int yr = (year != null) ? year : LocalDate.now().getYear();
        int mn = (month != null) ? month : LocalDate.now().getMonthValue();

        List<Map<String, Object>> calendar = attendanceService.getMonthlyCalendar(employeeId, yr, mn);
        boolean attendedToday = attendanceService.isAttendedToday(employeeId);

        Map<String, Object> resp = new HashMap<>();
        resp.put("calendar", calendar);
        resp.put("year", yr);
        resp.put("month", mn);
        resp.put("attendedToday", attendedToday);
        return ResponseEntity.ok(resp);
    }

    // Salary Calculation & View (Slide 16)
    @GetMapping("/{employeeId}/salary/calculate")
    public ResponseEntity<?> getSalaryCalculation(
            @PathVariable Long employeeId,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "month", required = false) Integer month) {

        int yr = (year != null) ? year : LocalDate.now().getYear();
        int mn = (month != null) ? month : LocalDate.now().getMonthValue();

        SalaryRecord record = salaryService.calculateMonthlySalary(employeeId, yr, mn);
        return ResponseEntity.ok(record);
    }

    // Mark Salary Paid (Slide 17)
    @PostMapping("/salary/{recordId}/pay")
    public ResponseEntity<?> markSalaryPaid(
            @PathVariable Long recordId,
            @RequestBody Map<String, String> body) {

        String mode = body.getOrDefault("paymentMode", "Online");
        SalaryRecord updated = salaryService.markSalaryPaid(recordId, mode);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Payment successful! Receipt PDF is ready to view and share.",
                "salaryRecord", updated
        ));
    }

    // Download Salary Receipt PDF (Slide 17)
    @GetMapping("/salary/{recordId}/pdf")
    public ResponseEntity<byte[]> downloadSalaryPdf(
            @PathVariable Long recordId,
            @RequestParam(value = "download", defaultValue = "false") boolean download) {
        byte[] pdfBytes = salaryService.getSalarySlipPdf(recordId);
        String disposition = download ? "attachment" : "inline";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=Salary_Receipt_" + recordId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    // Edit Employee Profile (Admin Point 3)
    @PostMapping("/{employeeId}/edit")
    public ResponseEntity<?> editEmployee(
            @PathVariable Long employeeId,
            @RequestParam("name") String name,
            @RequestParam("address") String address,
            @RequestParam("mobile") String mobile,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam("monthlySalary") Double monthlySalary,
            @RequestParam(value = "joiningDate", required = false) String joiningDate,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        Optional<Employee> empOpt = employeeRepository.findById(employeeId);
        if (empOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Employee emp = empOpt.get();
        emp.setName(name.trim());
        emp.setAddress(address.trim());
        emp.setMobile(mobile.trim());
        emp.setEmail(email != null ? email.trim() : "");
        emp.setMonthlySalary(monthlySalary);
        if (joiningDate != null && !joiningDate.isBlank()) {
            emp.setJoiningDate(joiningDate.trim());
        }

        if (photo != null && !photo.isEmpty()) {
            try {
                String filename = "emp_" + System.currentTimeMillis() + "_" + photo.getOriginalFilename();
                Path targetLocation = Paths.get("uploads").resolve(filename);
                Files.copy(photo.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                emp.setPhotoPath("/uploads/" + filename);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        User user = emp.getUser();
        if (user != null) {
            user.setFullName(name.trim());
            if (emp.getPhotoPath() != null) user.setProfilePhoto(emp.getPhotoPath());
            if (password != null && !password.isBlank()) {
                user.setPassword(passwordEncoder.encode(password.trim()));
            }
            userRepository.save(user);
        }

        Employee saved = employeeRepository.save(emp);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Employee profile updated successfully!",
                "employee", saved
        ));
    }

    // Employee Salary History (for Employee & Admin Point 3)
    @GetMapping("/{employeeId}/salary/history")
    public ResponseEntity<?> getEmployeeSalaryHistory(@PathVariable Long employeeId) {
        return ResponseEntity.ok(salaryService.getEmployeeSalaryHistorySummary(employeeId));
    }

    // Admin View: All Employees Monthly Salary History & Pending Ledger
    @GetMapping("/salary/all-history")
    public ResponseEntity<?> getAllEmployeesSalaryHistory() {
        return ResponseEntity.ok(salaryService.getAllSalaryRecords());
    }

    // Admin Salary Alerts (2nd of month notification check)
    @GetMapping("/salary/admin-alerts")
    public ResponseEntity<?> getAdminSalaryAlerts() {
        return ResponseEntity.ok(salaryService.getAdminSalaryAlerts());
    }
}

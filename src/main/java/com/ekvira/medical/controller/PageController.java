package com.ekvira.medical.controller;

import com.ekvira.medical.model.Attendance;
import com.ekvira.medical.model.Employee;
import com.ekvira.medical.model.User;
import com.ekvira.medical.repository.EmployeeRepository;
import com.ekvira.medical.repository.UserRepository;
import com.ekvira.medical.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Controller
public class PageController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AttendanceService attendanceService;

    private void populateUserAttributes(Model model, Authentication auth) {
        model.addAttribute("role", "ADMIN");
        model.addAttribute("username", "admin");
        model.addAttribute("fullName", "Admin");
        model.addAttribute("profilePhoto", "/images/default-avatar.svg");

        if (auth != null && auth.isAuthenticated()) {
            String username = auth.getName();
            userRepository.findByUsername(username).ifPresent(user -> {
                model.addAttribute("currentUser", user);
                model.addAttribute("username", user.getUsername());
                model.addAttribute("fullName", user.getFullName());
                model.addAttribute("role", user.getRole().replace("ROLE_", ""));
                model.addAttribute("profilePhoto", user.getProfilePhoto());
            });
        }
    }

    @GetMapping("/")
    public String index(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            for (GrantedAuthority ga : auth.getAuthorities()) {
                if (ga.getAuthority().equals("ROLE_ADMIN")) {
                    return "redirect:/admin/dashboard";
                } else if (ga.getAuthority().equals("ROLE_EMPLOYEE")) {
                    return "redirect:/employee/dashboard";
                }
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid Username or Password! Please try again.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "You have been logged out successfully.");
        }
        return "login";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "admin-dashboard";
    }

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "employee-dashboard";
    }

    @GetMapping("/medicines/search")
    public String medicineSearch(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "medicines-search";
    }

    @GetMapping("/stock/add")
    public String stockAdd(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "stock-add";
    }

    @GetMapping("/agency")
    public String agency(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "agency-billing";
    }

    @GetMapping("/agency/bills")
    public String agencyBills(@RequestParam(value = "agencyId", required = false) Long agencyId,
                              Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        model.addAttribute("selectedAgencyId", agencyId);
        return "agency-bills";
    }

    @GetMapping({"/employees", "/employees/add"})
    public String employees(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "employees";
    }

    @GetMapping({"/employees/attendance", "/employee/attendance"})
    public String employeeAttendance(@RequestParam(value = "employeeId", required = false) Long employeeId,
                                     Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        model.addAttribute("selectedEmployeeId", employeeId);
        return "employee-attendance";
    }

    @GetMapping("/employees/salary")
    public String employeeSalary(@RequestParam(value = "employeeId", required = false) Long employeeId,
                                 Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        model.addAttribute("selectedEmployeeId", employeeId);
        return "employee-salary";
    }

    @GetMapping("/shortlist")
    public String shortlist(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "shortlist";
    }

    @GetMapping("/billing")
    public String billing(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "billing";
    }

    @GetMapping("/borrowing")
    public String borrowing(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "borrowing";
    }

    @GetMapping("/profile")
    public String profile(Model model, Authentication auth) {
        populateUserAttributes(model, auth);
        return "profile";
    }

    // Universal Medical Store Attendance QR Scan Landing
    @GetMapping("/attendance/scan-qr")
    public String scanQrLanding(
            @RequestParam(value = "empId", required = false) Long empId,
            @RequestParam(value = "employeeId", required = false) Long employeeId,
            @RequestParam(value = "token", required = false) String token,
            Model model,
            Authentication auth) {

        Long targetId = empId != null ? empId : employeeId;

        // If targetId is not specified, check if logged-in user is an employee
        if (targetId == null && auth != null && auth.isAuthenticated()) {
            Optional<Employee> currentEmp = employeeRepository.findByUserUsername(auth.getName());
            if (currentEmp.isPresent()) {
                targetId = currentEmp.get().getId();
            }
        }

        // If employee is identified (logged in or passed as parameter):
        if (targetId != null) {
            Employee employee = employeeRepository.findById(targetId).orElse(null);
            if (employee == null) {
                model.addAttribute("success", false);
                model.addAttribute("isSelectionMode", false);
                model.addAttribute("errorMessage", "Employee record not found for ID: " + targetId);
                return "attendance-success";
            }

            boolean wasAlreadyPresent = attendanceService.isAttendedToday(targetId);
            Attendance attendance = attendanceService.markAttendanceWithQr(targetId, AttendanceService.STORE_QR_TOKEN);

            model.addAttribute("success", true);
            model.addAttribute("isSelectionMode", false);
            model.addAttribute("employee", employee);
            model.addAttribute("wasAlreadyPresent", wasAlreadyPresent);
            model.addAttribute("attendance", attendance);
            model.addAttribute("scanTime", attendance.getScanTime() != null ? attendance.getScanTime().toString().substring(0, 5) : "");
            model.addAttribute("todayDateFormatted", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
            return "attendance-success";
        }

        // If employee not identified yet (counter QR scanned from phone camera):
        // Show all store employees so any staff member can mark their attendance with 1 click!
        model.addAttribute("isSelectionMode", true);
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("todayDateFormatted", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
        return "attendance-success";
    }

    @PostMapping("/attendance/scan-qr/mark")
    public String markAttendanceFromSelection(
            @RequestParam("employeeId") Long employeeId,
            Model model) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null) {
            model.addAttribute("success", false);
            model.addAttribute("isSelectionMode", false);
            model.addAttribute("errorMessage", "Employee not found!");
            return "attendance-success";
        }

        boolean wasAlreadyPresent = attendanceService.isAttendedToday(employeeId);
        Attendance attendance = attendanceService.markAttendanceWithQr(employeeId, AttendanceService.STORE_QR_TOKEN);

        model.addAttribute("success", true);
        model.addAttribute("isSelectionMode", false);
        model.addAttribute("employee", employee);
        model.addAttribute("wasAlreadyPresent", wasAlreadyPresent);
        model.addAttribute("attendance", attendance);
        model.addAttribute("scanTime", attendance.getScanTime() != null ? attendance.getScanTime().toString().substring(0, 5) : "");
        model.addAttribute("todayDateFormatted", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
        return "attendance-success";
    }
}

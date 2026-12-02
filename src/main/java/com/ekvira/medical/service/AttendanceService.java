package com.ekvira.medical.service;

import com.ekvira.medical.model.Attendance;
import com.ekvira.medical.model.Employee;
import com.ekvira.medical.repository.AttendanceRepository;
import com.ekvira.medical.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // Secret QR code token placed in the medical store
    public static final String STORE_QR_TOKEN = "EKVIRA-STORE-ATTENDANCE-CHOPDA-2026";

    public boolean isValidQrToken(Long employeeId, String qrToken) {
        if (qrToken == null || qrToken.isBlank()) {
            return false;
        }
        String clean = qrToken.trim();
        if (clean.equals(STORE_QR_TOKEN) || clean.contains(STORE_QR_TOKEN)) {
            return true;
        }
        if (employeeId != null && (clean.equals("EKVIRA-EMP-" + employeeId + "-ATTENDANCE-2026") || clean.contains("EKVIRA-EMP-" + employeeId))) {
            return true;
        }
        return false;
    }

    @Transactional
    public Attendance markAttendanceWithQr(Long employeeId, String qrToken) {
        if (!isValidQrToken(employeeId, qrToken)) {
            throw new IllegalArgumentException("Invalid QR Code! Please scan the official New Ekvira Medical store QR code.");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));

        LocalDate today = LocalDate.now();
        Optional<Attendance> existing = attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, today);

        if (existing.isPresent()) {
            Attendance att = existing.get();
            att.setStatus("PRESENT");
            att.setScanTime(LocalTime.now());
            return attendanceRepository.save(att);
        } else {
            Attendance att = new Attendance(employee, today, "PRESENT", LocalTime.now());
            return attendanceRepository.save(att);
        }
    }

    public Optional<Attendance> getTodayAttendance(Long employeeId) {
        return attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, LocalDate.now());
    }

    @Transactional
    public Attendance markAttendanceManual(Long employeeId, LocalDate date, String status) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));

        Optional<Attendance> existing = attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, date);
        if (existing.isPresent()) {
            Attendance att = existing.get();
            att.setStatus(status);
            return attendanceRepository.save(att);
        } else {
            Attendance att = new Attendance(employee, date, status, LocalTime.now());
            return attendanceRepository.save(att);
        }
    }

    public List<Map<String, Object>> getMonthlyCalendar(Long employeeId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        List<Attendance> attendances = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(employeeId, start, end);

        Map<LocalDate, Attendance> attendanceMap = new HashMap<>();
        for (Attendance a : attendances) {
            attendanceMap.put(a.getAttendanceDate(), a);
        }

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> calendar = new ArrayList<>();

        for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
            LocalDate date = yearMonth.atDay(day);
            Map<String, Object> dayInfo = new HashMap<>();
            dayInfo.put("day", day);
            dayInfo.put("date", date.toString());
            dayInfo.put("dayOfWeek", date.getDayOfWeek().toString());

            if (attendanceMap.containsKey(date)) {
                Attendance att = attendanceMap.get(date);
                dayInfo.put("status", att.getStatus()); // PRESENT, ABSENT, HOLIDAY
                dayInfo.put("time", att.getScanTime() != null ? att.getScanTime().toString().substring(0, 5) : "");
            } else if (date.getDayOfWeek().getValue() == 7) { // Sunday holiday
                dayInfo.put("status", "HOLIDAY");
                dayInfo.put("time", "");
            } else if (date.isBefore(today)) {
                dayInfo.put("status", "ABSENT"); // Past date without attendance
                dayInfo.put("time", "");
            } else if (date.isEqual(today)) {
                dayInfo.put("status", "PENDING"); // Today not scanned yet
                dayInfo.put("time", "");
            } else {
                dayInfo.put("status", "FUTURE");
                dayInfo.put("time", "");
            }
            calendar.add(dayInfo);
        }

        return calendar;
    }

    public boolean isAttendedToday(Long employeeId) {
        return attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, LocalDate.now())
                .filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus()))
                .isPresent();
    }
}

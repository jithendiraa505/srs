package com.example.rtrs.springapp.controller;

import com.example.rtrs.springapp.model.Reservation;
import com.example.rtrs.springapp.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // 🔹 Admin: Reservations per day
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/reservations-per-day")
    public ResponseEntity<Map<LocalDate, Long>> getReservationsPerDay() {
        return ResponseEntity.ok(reportService.getReservationsPerDay());
    }

    // 🔹 Admin: Total users
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/users-count")
    public ResponseEntity<Long> getUserCount() {
        return ResponseEntity.ok(reportService.getUserCount());
    }

    // 🔹 Owner: Reservations per day
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/owner/reservations-per-day")
    public ResponseEntity<Map<LocalDate, Long>> getOwnerReservationsPerDay() {
        return ResponseEntity.ok(reportService.getOwnerReservationsPerDay());
    }

    // 🔹 Owner: Reservation status breakdown
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/owner/reservations-status")
    public ResponseEntity<Map<Reservation.Status, Long>> getOwnerReservationStatusBreakdown() {
        return ResponseEntity.ok(reportService.getOwnerReservationStatusBreakdown());
    }
}

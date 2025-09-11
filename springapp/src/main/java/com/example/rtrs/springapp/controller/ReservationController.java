package com.example.rtrs.springapp.controller;

import com.example.rtrs.springapp.dto.ReservationRequest;
import com.example.rtrs.springapp.dto.ReservationResponse;
import com.example.rtrs.springapp.dto.ReservationUpdateRequest;
import com.example.rtrs.springapp.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // 🔹 Customer books a reservation
    @PostMapping("/customer/book")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReservationResponse> bookReservation(@Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.ok(reservationService.bookReservation(request));
    }

    // 🔹 Customer cancels a reservation
    @PutMapping("/customer/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.cancelReservation(id));
    }

    // 🔹 Customer views their reservations
    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations() {
        return ResponseEntity.ok(reservationService.getCustomerReservations());
    }

    // 🔹 Owner views reservations for their restaurants
    @GetMapping("/owner")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<List<ReservationResponse>> getOwnerReservations() {
        return ResponseEntity.ok(reservationService.getOwnerReservations());
    }

    // 🔹 Owner/Admin updates reservation status (confirm/reject)
    @PutMapping("/owner/{id}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public ResponseEntity<ReservationResponse> updateReservation(@PathVariable Long id,
                                                                 @Valid @RequestBody ReservationUpdateRequest request) {
        return ResponseEntity.ok(reservationService.updateReservation(id, request));
    }
}

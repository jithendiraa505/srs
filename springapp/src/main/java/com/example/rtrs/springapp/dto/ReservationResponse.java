package com.example.rtrs.springapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

import com.example.rtrs.springapp.model.Reservation;

@Data
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private String restaurantName;
    private String customerName;
    private LocalDate date;
    private LocalTime time;
    private int partySize;
    private Reservation.Status status;
}

package com.example.rtrs.springapp.dto;

import com.example.rtrs.springapp.model.Reservation;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReservationUpdateRequest {

    @NotNull(message = "Status is required")
    private Reservation.Status status;
}

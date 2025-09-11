package com.example.rtrs.springapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rtrs.springapp.model.Reservation;
import com.example.rtrs.springapp.model.Restaurant;
import com.example.rtrs.springapp.model.User;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomer(User customer);
    List<Reservation> findByRestaurant(Restaurant restaurant);
    List<Reservation> findByStatus(Reservation.Status status);
}

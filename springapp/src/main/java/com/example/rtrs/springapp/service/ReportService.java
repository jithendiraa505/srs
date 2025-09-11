package com.example.rtrs.springapp.service;

import com.example.rtrs.springapp.model.Reservation;
import com.example.rtrs.springapp.model.Restaurant;
import com.example.rtrs.springapp.model.User;
import com.example.rtrs.springapp.repository.ReservationRepository;
import com.example.rtrs.springapp.repository.RestaurantRepository;
import com.example.rtrs.springapp.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public ReportService(ReservationRepository reservationRepository,
                         RestaurantRepository restaurantRepository,
                         UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // 📊 Admin: Reservations per day (all restaurants)
    public Map<LocalDate, Long> getReservationsPerDay() {
        return reservationRepository.findAll().stream()
                .collect(Collectors.groupingBy(Reservation::getReservationDate, Collectors.counting()));
    }

    // 📊 Admin: Count of active users
    public long getUserCount() {
        return userRepository.count();
    }

    // 📊 Owner: Reservations per day (for their restaurants only)
    public Map<LocalDate, Long> getOwnerReservationsPerDay() {
        User owner = getCurrentUser();
        List<Restaurant> ownedRestaurants = restaurantRepository.findByOwner(owner);

        return ownedRestaurants.stream()
                .flatMap(r -> reservationRepository.findByRestaurant(r).stream())
                .collect(Collectors.groupingBy(Reservation::getReservationDate, Collectors.counting()));
    }

    // 📊 Owner: Reservation status breakdown
    public Map<Reservation.Status, Long> getOwnerReservationStatusBreakdown() {
        User owner = getCurrentUser();
        List<Restaurant> ownedRestaurants = restaurantRepository.findByOwner(owner);

        return ownedRestaurants.stream()
                .flatMap(r -> reservationRepository.findByRestaurant(r).stream())
                .collect(Collectors.groupingBy(Reservation::getStatus, Collectors.counting()));
    }
}

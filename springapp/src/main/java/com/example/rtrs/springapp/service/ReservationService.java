package com.example.rtrs.springapp.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.rtrs.springapp.dto.ReservationRequest;
import com.example.rtrs.springapp.dto.ReservationResponse;
import com.example.rtrs.springapp.dto.ReservationUpdateRequest;
import com.example.rtrs.springapp.exception.ResourceNotFoundException;
import com.example.rtrs.springapp.model.Reservation;
import com.example.rtrs.springapp.model.Restaurant;
import com.example.rtrs.springapp.model.User;
import com.example.rtrs.springapp.repository.ReservationRepository;
import com.example.rtrs.springapp.repository.RestaurantRepository;
import com.example.rtrs.springapp.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReservationService(ReservationRepository reservationRepository,
                              RestaurantRepository restaurantRepository,
                              UserRepository userRepository,
                              NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    // Customer books a reservation
    public ReservationResponse bookReservation(ReservationRequest request) {
        User customer = getCurrentUser();
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + request.getRestaurantId()));

        Reservation reservation = Reservation.builder()
                .restaurant(restaurant)
                .customer(customer)
                .reservationDate(request.getReservationDate())
                .reservationTime(request.getReservationTime())
                .partySize(request.getPartySize())
                .status(Reservation.Status.PENDING)
                .build();

        reservationRepository.save(reservation);

        // 🔔 Notifications
        notificationService.sendNotification(
                restaurant.getOwner(),
                "New reservation request from " + customer.getName() + " at " + restaurant.getName()
        );
        notificationService.sendNotification(
                customer,
                "Your reservation request at " + restaurant.getName() + " is pending confirmation."
        );

        return mapToResponse(reservation);
    }

    // Customer views their reservations
    public List<ReservationResponse> getCustomerReservations() {
        User customer = getCurrentUser();
        return reservationRepository.findByCustomer(customer)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // Owner views reservations for their restaurant(s)
    public List<ReservationResponse> getOwnerReservations() {
        User owner = getCurrentUser();
        List<Restaurant> ownedRestaurants = restaurantRepository.findByOwner(owner);

        return ownedRestaurants.stream()
                .flatMap(r -> reservationRepository.findByRestaurant(r).stream())
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Owner/Admin updates reservation status
    public ReservationResponse updateReservation(Long reservationId, ReservationUpdateRequest request) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        reservation.setStatus(request.getStatus());
        reservationRepository.save(reservation);

        // 🔔 Notifications
        String msg = (request.getStatus() == Reservation.Status.CONFIRMED)
                ? "Your reservation at " + reservation.getRestaurant().getName() + " has been CONFIRMED."
                : "Your reservation at " + reservation.getRestaurant().getName() + " has been REJECTED.";
        notificationService.sendNotification(reservation.getCustomer(), msg);

        return mapToResponse(reservation);
    }

    // Customer cancels their reservation
    public ReservationResponse cancelReservation(Long reservationId) {
        User customer = getCurrentUser();
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        if (!reservation.getCustomer().getId().equals(customer.getId())) {
            throw new ResourceNotFoundException("You can only cancel your own reservations");
        }

        reservation.setStatus(Reservation.Status.CANCELED);
        reservationRepository.save(reservation);

        // 🔔 Notifications
        notificationService.sendNotification(
                reservation.getRestaurant().getOwner(),
                "Reservation from " + customer.getName() + " at " + reservation.getRestaurant().getName() + " was canceled."
        );

        return mapToResponse(reservation);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getRestaurant().getName(),
                reservation.getCustomer().getName(),
                reservation.getReservationDate(),
                reservation.getReservationTime(),
                reservation.getPartySize(),
                reservation.getStatus()
        );
    }
}

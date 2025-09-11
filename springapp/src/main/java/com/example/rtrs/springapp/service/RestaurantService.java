package com.example.rtrs.springapp.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.rtrs.springapp.dto.RestaurantRequest;
import com.example.rtrs.springapp.dto.RestaurantResponse;
import com.example.rtrs.springapp.exception.ResourceNotFoundException;
import com.example.rtrs.springapp.model.Restaurant;
import com.example.rtrs.springapp.model.User;
import com.example.rtrs.springapp.repository.RestaurantRepository;
import com.example.rtrs.springapp.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    // 🔹 Create restaurant (Owner)
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        User owner = getCurrentUser();

        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .address(request.getAddress())
                .cuisineType(request.getCuisineType())
                .hoursOfOperation(request.getHoursOfOperation())
                .owner(owner)
                .build();

        restaurantRepository.save(restaurant);

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getCuisineType(),
                restaurant.getHoursOfOperation(),
                owner.getName()
        );
    }

    // 🔹 Get all restaurants
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(r -> new RestaurantResponse(
                        r.getId(),
                        r.getName(),
                        r.getAddress(),
                        r.getCuisineType(),
                        r.getHoursOfOperation(),
                        r.getOwner().getName()))
                .collect(Collectors.toList());
    }

    // 🔹 Update restaurant (Owner)
    public RestaurantResponse updateRestaurant(Long id, RestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));

        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setHoursOfOperation(request.getHoursOfOperation());

        restaurantRepository.save(restaurant);

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getCuisineType(),
                restaurant.getHoursOfOperation(),
                restaurant.getOwner().getName()
        );
    }

    // 🔹 Delete restaurant
    public void deleteRestaurant(Long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + id);
        }
        restaurantRepository.deleteById(id);
    }

    // 🔎 Search restaurants (Customer)
    public List<RestaurantResponse> searchRestaurants(String name, String cuisine, String address) {
        List<Restaurant> results;

        if (name != null && !name.isEmpty()) {
            results = restaurantRepository.findByNameContainingIgnoreCase(name);
        } else if (cuisine != null && !cuisine.isEmpty()) {
            results = restaurantRepository.findByCuisineTypeContainingIgnoreCase(cuisine);
        } else if (address != null && !address.isEmpty()) {
            results = restaurantRepository.findByAddressContainingIgnoreCase(address);
        } else {
            results = restaurantRepository.findAll(); // fallback
        }

        return results.stream()
                .map(r -> new RestaurantResponse(
                        r.getId(),
                        r.getName(),
                        r.getAddress(),
                        r.getCuisineType(),
                        r.getHoursOfOperation(),
                        r.getOwner().getName()))
                .collect(Collectors.toList());
    }
}

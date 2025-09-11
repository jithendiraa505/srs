package com.example.rtrs.springapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.rtrs.springapp.model.Restaurant;
import com.example.rtrs.springapp.model.User;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    // 🔹 Owner's restaurants
    List<Restaurant> findByOwner(User owner);
    
    // 🔎 Search filters
    List<Restaurant> findByCuisineTypeContainingIgnoreCase(String cuisineType);
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    List<Restaurant> findByAddressContainingIgnoreCase(String address); // ✅ Added
}

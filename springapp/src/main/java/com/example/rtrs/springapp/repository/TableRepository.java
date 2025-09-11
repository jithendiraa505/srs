package com.example.rtrs.springapp.repository;

import com.example.rtrs.springapp.model.TableEntity;
import com.example.rtrs.springapp.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TableRepository extends JpaRepository<TableEntity, Long> {
    List<TableEntity> findByRestaurant(Restaurant restaurant);
}

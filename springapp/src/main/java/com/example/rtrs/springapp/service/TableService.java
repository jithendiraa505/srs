package com.example.rtrs.springapp.service;

import org.springframework.stereotype.Service;

import com.example.rtrs.springapp.dto.TableRequest;
import com.example.rtrs.springapp.dto.TableResponse;
import com.example.rtrs.springapp.model.Restaurant;
import com.example.rtrs.springapp.model.TableEntity;
import com.example.rtrs.springapp.repository.RestaurantRepository;
import com.example.rtrs.springapp.repository.TableRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TableService {

    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public TableService(TableRepository tableRepository, RestaurantRepository restaurantRepository) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public TableResponse addTable(Long restaurantId, TableRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        TableEntity table = TableEntity.builder()
                .tableNumber(request.getTableNumber())
                .capacity(request.getCapacity())
                .restaurant(restaurant)
                .build();

        tableRepository.save(table);

        return new TableResponse(table.getId(), table.getTableNumber(), table.getCapacity());
    }

    public List<TableResponse> getTables(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        return tableRepository.findByRestaurant(restaurant).stream()
                .map(t -> new TableResponse(t.getId(), t.getTableNumber(), t.getCapacity()))
                .collect(Collectors.toList());
    }

    public void deleteTable(Long tableId) {
        tableRepository.deleteById(tableId);
    }
}

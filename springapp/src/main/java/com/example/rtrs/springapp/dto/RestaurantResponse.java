package com.example.rtrs.springapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String cuisineType;
    private String hoursOfOperation;
    private String ownerName;
}

package com.example.rtrs.springapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TableResponse {
    private Long id;
    private int tableNumber;
    private int capacity;
}

package com.example.rtrs.springapp.controller;

import com.example.rtrs.springapp.dto.TableRequest;
import com.example.rtrs.springapp.dto.TableResponse;
import com.example.rtrs.springapp.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    // 🔹 Owner adds a new table to a restaurant
    @PostMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<TableResponse> addTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody TableRequest request) {
        return ResponseEntity.ok(tableService.addTable(restaurantId, request));
    }

    // 🔹 View all tables in a restaurant
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableResponse>> getTables(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(tableService.getTables(restaurantId));
    }

    // 🔹 Owner deletes a table
    @DeleteMapping("/{tableId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> deleteTable(@PathVariable Long tableId) {
        tableService.deleteTable(tableId);
        return ResponseEntity.noContent().build();
    }
}

package com.manzhan.controller;

import com.manzhan.entity.Exhibition;
import com.manzhan.service.ExhibitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/exhibitions")
@RequiredArgsConstructor
public class ExhibitionController {
    private final ExhibitionService exhibitionService;
    
    @GetMapping
    public ResponseEntity<List<Exhibition>> getAll() {
        return ResponseEntity.ok(exhibitionService.findAll());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Exhibition>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(exhibitionService.findByStatus(status));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Exhibition> getById(@PathVariable Long id) {
        return exhibitionService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}

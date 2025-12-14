package com.cinema.controller;

import com.cinema.model.Theater;
import com.cinema.service.TheaterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/theaters")
@CrossOrigin(origins = "*")
public class TheaterController {
    
    @Autowired
    private TheaterService theaterService;
    
    @GetMapping
    public ResponseEntity<List<Theater>> getAllTheaters() {
        return ResponseEntity.ok(theaterService.getAllTheaters());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<Theater>> getActiveTheaters() {
        return ResponseEntity.ok(theaterService.getActiveTheaters());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Theater> getTheaterById(@PathVariable Long id) {
        return theaterService.getTheaterById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Theater> createTheater(@Valid @RequestBody Theater theater) {
        Theater created = theaterService.createTheater(theater);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Theater> updateTheater(@PathVariable Long id, @Valid @RequestBody Theater theater) {
        try {
            Theater updated = theaterService.updateTheater(id, theater);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTheater(@PathVariable Long id) {
        try {
            theaterService.deleteTheater(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Theater>> getTheatersByType(@PathVariable Theater.TheaterType type) {
        return ResponseEntity.ok(theaterService.getTheatersByType(type));
    }
    
    @GetMapping("/3d")
    public ResponseEntity<List<Theater>> get3DTheaters() {
        return ResponseEntity.ok(theaterService.get3DTheaters());
    }
    
    @GetMapping("/imax")
    public ResponseEntity<List<Theater>> getImaxTheaters() {
        return ResponseEntity.ok(theaterService.getImaxTheaters());
    }
}

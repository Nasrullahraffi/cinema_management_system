package com.cinema.controller;

import com.cinema.model.Showtime;
import com.cinema.service.ShowtimeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/showtimes")
@CrossOrigin(origins = "*")
public class ShowtimeController {
    
    @Autowired
    private ShowtimeService showtimeService;
    
    @GetMapping
    public ResponseEntity<List<Showtime>> getAllShowtimes() {
        return ResponseEntity.ok(showtimeService.getAllShowtimes());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<Showtime>> getActiveShowtimes() {
        return ResponseEntity.ok(showtimeService.getActiveShowtimes());
    }
    
    @GetMapping("/available")
    public ResponseEntity<List<Showtime>> getAvailableShowtimes() {
        return ResponseEntity.ok(showtimeService.getAvailableShowtimes());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Showtime> getShowtimeById(@PathVariable Long id) {
        return showtimeService.getShowtimeById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createShowtime(@RequestBody Map<String, Object> request) {
        try {
            Long movieId = Long.valueOf(request.get("movieId").toString());
            Long theaterId = Long.valueOf(request.get("theaterId").toString());
            
            Showtime showtime = new Showtime();
            showtime.setStartTime(LocalDateTime.parse(request.get("startTime").toString()));
            showtime.setPrice(new java.math.BigDecimal(request.get("price").toString()));
            
            Showtime created = showtimeService.createShowtime(movieId, theaterId, showtime);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateShowtime(@PathVariable Long id, @Valid @RequestBody Showtime showtime) {
        try {
            Showtime updated = showtimeService.updateShowtime(id, showtime);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShowtime(@PathVariable Long id) {
        try {
            showtimeService.deleteShowtime(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Showtime>> getShowtimesForMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(showtimeService.getShowtimesForMovie(movieId));
    }
    
    @GetMapping("/movie/{movieId}/upcoming")
    public ResponseEntity<List<Showtime>> getUpcomingShowtimesForMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(showtimeService.getUpcomingShowtimesForMovie(movieId));
    }
    
    @GetMapping("/theater/{theaterId}")
    public ResponseEntity<List<Showtime>> getShowtimesForTheater(@PathVariable Long theaterId) {
        return ResponseEntity.ok(showtimeService.getShowtimesForTheater(theaterId));
    }
    
    @GetMapping("/range")
    public ResponseEntity<List<Showtime>> getShowtimesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(showtimeService.getShowtimesByDateRange(start, end));
    }
}

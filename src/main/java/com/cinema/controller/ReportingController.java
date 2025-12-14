package com.cinema.controller;

import com.cinema.service.ReportingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportingController {
    
    @Autowired
    private ReportingService reportingService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        return ResponseEntity.ok(reportingService.getDashboardSummary());
    }
    
    @GetMapping("/revenue/daily")
    public ResponseEntity<Map<String, Object>> getDailyRevenueReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reportingService.getDailyRevenueReport(date));
    }
    
    @GetMapping("/revenue/monthly")
    public ResponseEntity<Map<String, Object>> getMonthlyRevenueReport(
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(reportingService.getMonthlyRevenueReport(year, month));
    }
    
    @GetMapping("/movies/{movieId}/performance")
    public ResponseEntity<Map<String, Object>> getMoviePerformanceReport(@PathVariable Long movieId) {
        try {
            return ResponseEntity.ok(reportingService.getMoviePerformanceReport(movieId));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/movies/top")
    public ResponseEntity<List<Map<String, Object>>> getTopMoviesByRevenue(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reportingService.getTopMoviesByRevenue(limit));
    }
    
    @GetMapping("/bookings/statistics")
    public ResponseEntity<Map<String, Object>> getBookingStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(reportingService.getBookingStatistics(start, end));
    }
    
    @GetMapping("/customers/analytics")
    public ResponseEntity<Map<String, Object>> getCustomerAnalytics() {
        return ResponseEntity.ok(reportingService.getCustomerAnalytics());
    }
    
    @GetMapping("/payments/methods")
    public ResponseEntity<Map<String, Object>> getPaymentMethodAnalysis() {
        return ResponseEntity.ok(reportingService.getPaymentMethodAnalysis());
    }
}

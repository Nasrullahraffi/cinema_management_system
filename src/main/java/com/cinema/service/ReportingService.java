package com.cinema.service;

import com.cinema.model.*;
import com.cinema.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    // Revenue Reports
    public Map<String, Object> getDailyRevenueReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        
        Map<String, Object> report = new HashMap<>();
        report.put("date", date);
        report.put("totalRevenue", paymentRepository.calculateTotalRevenue(start, end));
        report.put("totalTransactions", paymentRepository.countCompletedPayments(start, end));
        report.put("bookings", bookingRepository.findByDateRange(start, end).size());
        
        return report;
    }
    
    public Map<String, Object> getMonthlyRevenueReport(int year, int month) {
        LocalDateTime start = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusSeconds(1);
        
        Map<String, Object> report = new HashMap<>();
        report.put("year", year);
        report.put("month", month);
        report.put("totalRevenue", paymentRepository.calculateTotalRevenue(start, end));
        report.put("totalTransactions", paymentRepository.countCompletedPayments(start, end));
        
        // Daily breakdown
        List<Map<String, Object>> dailyBreakdown = new ArrayList<>();
        LocalDate currentDate = start.toLocalDate();
        while (!currentDate.isAfter(end.toLocalDate())) {
            Map<String, Object> daily = getDailyRevenueReport(currentDate);
            dailyBreakdown.add(daily);
            currentDate = currentDate.plusDays(1);
        }
        report.put("dailyBreakdown", dailyBreakdown);
        
        return report;
    }
    
    // Movie Performance Reports
    public Map<String, Object> getMoviePerformanceReport(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new RuntimeException("Movie not found"));
        
        List<Showtime> showtimes = showtimeRepository.findByMovieId(movieId);
        
        int totalBookings = 0;
        int totalSeatsBooked = 0;
        int totalSeatsAvailable = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        
        for (Showtime showtime : showtimes) {
            List<Booking> bookings = bookingRepository.findByShowtimeId(showtime.getId());
            for (Booking booking : bookings) {
                if (booking.getStatus() != Booking.BookingStatus.CANCELLED) {
                    totalBookings++;
                    totalSeatsBooked += booking.getNumberOfSeats();
                    if (booking.getPayment() != null && 
                        booking.getPayment().getStatus() == Payment.PaymentStatus.COMPLETED) {
                        totalRevenue = totalRevenue.add(booking.getFinalAmount());
                    }
                }
            }
            totalSeatsAvailable += showtime.getTheater().getTotalSeats();
        }
        
        Map<String, Object> report = new HashMap<>();
        report.put("movieId", movieId);
        report.put("movieTitle", movie.getTitle());
        report.put("totalShowtimes", showtimes.size());
        report.put("totalBookings", totalBookings);
        report.put("totalSeatsBooked", totalSeatsBooked);
        report.put("totalSeatsAvailable", totalSeatsAvailable);
        report.put("occupancyRate", totalSeatsAvailable > 0 ? 
            (double) totalSeatsBooked / totalSeatsAvailable * 100 : 0);
        report.put("totalRevenue", totalRevenue);
        
        return report;
    }
    
    public List<Map<String, Object>> getTopMoviesByRevenue(int limit) {
        List<Movie> movies = movieRepository.findByIsActiveTrue();
        
        List<Map<String, Object>> movieReports = movies.stream()
            .map(movie -> getMoviePerformanceReport(movie.getId()))
            .sorted((a, b) -> ((BigDecimal) b.get("totalRevenue"))
                .compareTo((BigDecimal) a.get("totalRevenue")))
            .limit(limit)
            .collect(Collectors.toList());
        
        return movieReports;
    }
    
    // Booking Statistics
    public Map<String, Object> getBookingStatistics(LocalDateTime start, LocalDateTime end) {
        List<Booking> bookings = bookingRepository.findByDateRange(start, end);
        
        long totalBookings = bookings.size();
        long confirmedBookings = bookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED).count();
        long cancelledBookings = bookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.CANCELLED).count();
        long pendingBookings = bookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.PENDING).count();
        
        int totalSeats = bookings.stream()
            .filter(b -> b.getStatus() != Booking.BookingStatus.CANCELLED)
            .mapToInt(Booking::getNumberOfSeats).sum();
        
        BigDecimal totalValue = bookings.stream()
            .filter(b -> b.getStatus() != Booking.BookingStatus.CANCELLED)
            .map(Booking::getFinalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("periodStart", start);
        stats.put("periodEnd", end);
        stats.put("totalBookings", totalBookings);
        stats.put("confirmedBookings", confirmedBookings);
        stats.put("cancelledBookings", cancelledBookings);
        stats.put("pendingBookings", pendingBookings);
        stats.put("cancellationRate", totalBookings > 0 ? 
            (double) cancelledBookings / totalBookings * 100 : 0);
        stats.put("totalSeatsBooked", totalSeats);
        stats.put("totalBookingValue", totalValue);
        stats.put("averageBookingValue", totalBookings > 0 ? 
            totalValue.divide(BigDecimal.valueOf(totalBookings), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        
        return stats;
    }
    
    // Customer Analytics
    public Map<String, Object> getCustomerAnalytics() {
        List<Customer> customers = customerRepository.findAll();
        
        Map<Customer.MembershipType, Long> membershipDistribution = customers.stream()
            .collect(Collectors.groupingBy(Customer::getMembershipType, Collectors.counting()));
        
        List<Customer> topCustomers = customerRepository.findTopCustomers(100);
        
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalCustomers", customers.size());
        analytics.put("activeCustomers", customers.stream().filter(Customer::isActive).count());
        analytics.put("membershipDistribution", membershipDistribution);
        analytics.put("topCustomersByPoints", topCustomers.stream()
            .limit(10)
            .map(c -> Map.of(
                "id", c.getId(),
                "name", c.getName(),
                "email", c.getEmail(),
                "points", c.getLoyaltyPoints(),
                "membership", c.getMembershipType()
            ))
            .collect(Collectors.toList()));
        
        return analytics;
    }
    
    // Payment Method Analysis
    public Map<String, Object> getPaymentMethodAnalysis() {
        List<Object[]> revenueByMethod = paymentRepository.getRevenueByPaymentMethod();
        
        Map<String, BigDecimal> methodRevenue = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        
        for (Object[] row : revenueByMethod) {
            Payment.PaymentMethod method = (Payment.PaymentMethod) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            methodRevenue.put(method.name(), amount);
            total = total.add(amount);
        }
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("revenueByMethod", methodRevenue);
        analysis.put("totalRevenue", total);
        
        // Calculate percentages
        Map<String, Double> percentages = new HashMap<>();
        for (Map.Entry<String, BigDecimal> entry : methodRevenue.entrySet()) {
            double percentage = total.compareTo(BigDecimal.ZERO) > 0 ?
                entry.getValue().divide(total, 4, RoundingMode.HALF_UP).doubleValue() * 100 : 0;
            percentages.put(entry.getKey(), percentage);
        }
        analysis.put("percentageByMethod", percentages);
        
        return analysis;
    }
    
    // Dashboard Summary
    public Map<String, Object> getDashboardSummary() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime todayEnd = now.toLocalDate().atTime(LocalTime.MAX);
        LocalDateTime monthStart = now.toLocalDate().withDayOfMonth(1).atStartOfDay();
        
        Map<String, Object> summary = new HashMap<>();
        
        // Today's stats
        summary.put("todayRevenue", paymentRepository.calculateTotalRevenue(todayStart, todayEnd));
        summary.put("todayBookings", bookingRepository.findByDateRange(todayStart, todayEnd).size());
        
        // Monthly stats
        summary.put("monthlyRevenue", paymentRepository.calculateTotalRevenue(monthStart, todayEnd));
        summary.put("monthlyBookings", bookingRepository.findByDateRange(monthStart, todayEnd).size());
        
        // Totals
        summary.put("totalMovies", movieRepository.findByIsActiveTrue().size());
        summary.put("totalCustomers", customerRepository.findByIsActiveTrue().size());
        summary.put("upcomingShowtimes", showtimeRepository.findAvailableShowtimes(now).size());
        
        // Top performing movie this month
        List<Map<String, Object>> topMovies = getTopMoviesByRevenue(1);
        if (!topMovies.isEmpty()) {
            summary.put("topMovie", topMovies.get(0));
        }
        
        return summary;
    }
}

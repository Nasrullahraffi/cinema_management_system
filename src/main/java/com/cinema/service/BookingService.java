package com.cinema.service;

import com.cinema.model.Booking;
import com.cinema.model.Customer;
import com.cinema.model.Showtime;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.CustomerRepository;
import com.cinema.repository.ShowtimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @Autowired
    private ShowtimeService showtimeService;
    
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
    
    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }
    
    public Optional<Booking> getBookingByReference(String reference) {
        return bookingRepository.findByBookingReference(reference);
    }
    
    public Booking createBooking(Long customerId, Long showtimeId, Integer numberOfSeats, String seatNumbers) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        Showtime showtime = showtimeRepository.findById(showtimeId)
            .orElseThrow(() -> new RuntimeException("Showtime not found"));
        
        // Check seat availability
        if (showtime.getAvailableSeats() < numberOfSeats) {
            throw new RuntimeException("Not enough seats available. Available: " + showtime.getAvailableSeats());
        }
        
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setShowtime(showtime);
        booking.setNumberOfSeats(numberOfSeats);
        booking.setSeatNumbers(seatNumbers);
        booking.setTotalAmount(showtime.getPrice().multiply(BigDecimal.valueOf(numberOfSeats)));
        
        // Apply membership discount
        BigDecimal discount = calculateDiscount(customer, booking.getTotalAmount());
        booking.setDiscountAmount(discount);
        booking.setFinalAmount(booking.getTotalAmount().subtract(discount));
        
        booking.setStatus(Booking.BookingStatus.PENDING);
        
        // Update available seats
        showtimeService.updateAvailableSeats(showtimeId, numberOfSeats);
        
        return bookingRepository.save(booking);
    }
    
    private BigDecimal calculateDiscount(Customer customer, BigDecimal amount) {
        double discountRate = 0.0;
        switch (customer.getMembershipType()) {
            case PLATINUM: discountRate = 0.15; break;
            case GOLD: discountRate = 0.10; break;
            case SILVER: discountRate = 0.05; break;
            default: discountRate = 0.0;
        }
        return amount.multiply(BigDecimal.valueOf(discountRate));
    }
    
    public Booking confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }
    
    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }
        
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        
        // Restore seats
        Showtime showtime = booking.getShowtime();
        showtime.setAvailableSeats(showtime.getAvailableSeats() + booking.getNumberOfSeats());
        showtimeRepository.save(showtime);
        
        return bookingRepository.save(booking);
    }
    
    public List<Booking> getCustomerBookings(Long customerId) {
        return bookingRepository.findCustomerBookingHistory(customerId);
    }
    
    public List<Booking> getBookingsByShowtime(Long showtimeId) {
        return bookingRepository.findByShowtimeId(showtimeId);
    }
    
    public List<Booking> getBookingsByStatus(Booking.BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }
    
    public List<Booking> getBookingsByDateRange(LocalDateTime start, LocalDateTime end) {
        return bookingRepository.findByDateRange(start, end);
    }
}

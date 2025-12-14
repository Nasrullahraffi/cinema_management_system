package com.cinema.repository;

import com.cinema.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    Optional<Booking> findByBookingReference(String bookingReference);
    
    List<Booking> findByCustomerId(Long customerId);
    
    List<Booking> findByShowtimeId(Long showtimeId);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    @Query("SELECT b FROM Booking b WHERE b.bookingTime >= :start AND b.bookingTime <= :end")
    List<Booking> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT b FROM Booking b WHERE b.customer.id = :customerId ORDER BY b.bookingTime DESC")
    List<Booking> findCustomerBookingHistory(@Param("customerId") Long customerId);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.showtime.id = :showtimeId AND b.status != 'CANCELLED'")
    Long countActiveBookingsForShowtime(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT SUM(b.numberOfSeats) FROM Booking b WHERE b.showtime.id = :showtimeId AND b.status != 'CANCELLED'")
    Integer countBookedSeatsForShowtime(@Param("showtimeId") Long showtimeId);
}

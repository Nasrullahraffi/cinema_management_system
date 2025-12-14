package com.cinema.repository;

import com.cinema.model.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    
    List<Showtime> findByIsActiveTrue();
    
    List<Showtime> findByMovieId(Long movieId);
    
    List<Showtime> findByTheaterId(Long theaterId);
    
    @Query("SELECT s FROM Showtime s WHERE s.isActive = true AND s.startTime >= :start AND s.startTime <= :end")
    List<Showtime> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT s FROM Showtime s WHERE s.movie.id = :movieId AND s.startTime >= :now AND s.isActive = true ORDER BY s.startTime")
    List<Showtime> findUpcomingShowtimesForMovie(@Param("movieId") Long movieId, @Param("now") LocalDateTime now);
    
    @Query("SELECT s FROM Showtime s WHERE s.startTime >= :now AND s.isActive = true AND s.availableSeats > 0 ORDER BY s.startTime")
    List<Showtime> findAvailableShowtimes(@Param("now") LocalDateTime now);
    
    @Query("SELECT s FROM Showtime s WHERE s.theater.id = :theaterId AND s.startTime >= :start AND s.endTime <= :end")
    List<Showtime> findConflictingShowtimes(@Param("theaterId") Long theaterId, 
                                             @Param("start") LocalDateTime start, 
                                             @Param("end") LocalDateTime end);
}

package com.cinema.service;

import com.cinema.model.Movie;
import com.cinema.model.Showtime;
import com.cinema.model.Theater;
import com.cinema.repository.MovieRepository;
import com.cinema.repository.ShowtimeRepository;
import com.cinema.repository.TheaterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ShowtimeService {
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private TheaterRepository theaterRepository;
    
    public List<Showtime> getAllShowtimes() {
        return showtimeRepository.findAll();
    }
    
    public List<Showtime> getActiveShowtimes() {
        return showtimeRepository.findByIsActiveTrue();
    }
    
    public Optional<Showtime> getShowtimeById(Long id) {
        return showtimeRepository.findById(id);
    }
    
    public Showtime createShowtime(Long movieId, Long theaterId, Showtime showtime) {
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new RuntimeException("Movie not found with id: " + movieId));
        Theater theater = theaterRepository.findById(theaterId)
            .orElseThrow(() -> new RuntimeException("Theater not found with id: " + theaterId));
        
        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setAvailableSeats(theater.getTotalSeats());
        showtime.calculateEndTime();
        
        // Check for conflicts
        List<Showtime> conflicts = showtimeRepository.findConflictingShowtimes(
            theaterId, showtime.getStartTime(), showtime.getEndTime());
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("There is a scheduling conflict in this theater");
        }
        
        return showtimeRepository.save(showtime);
    }
    
    public Showtime updateShowtime(Long id, Showtime showtimeDetails) {
        Showtime showtime = showtimeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Showtime not found with id: " + id));
        
        showtime.setStartTime(showtimeDetails.getStartTime());
        showtime.setPrice(showtimeDetails.getPrice());
        showtime.calculateEndTime();
        
        return showtimeRepository.save(showtime);
    }
    
    public void deleteShowtime(Long id) {
        Showtime showtime = showtimeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Showtime not found with id: " + id));
        showtime.setActive(false);
        showtimeRepository.save(showtime);
    }
    
    public List<Showtime> getShowtimesForMovie(Long movieId) {
        return showtimeRepository.findByMovieId(movieId);
    }
    
    public List<Showtime> getUpcomingShowtimesForMovie(Long movieId) {
        return showtimeRepository.findUpcomingShowtimesForMovie(movieId, LocalDateTime.now());
    }
    
    public List<Showtime> getShowtimesForTheater(Long theaterId) {
        return showtimeRepository.findByTheaterId(theaterId);
    }
    
    public List<Showtime> getShowtimesByDateRange(LocalDateTime start, LocalDateTime end) {
        return showtimeRepository.findByDateRange(start, end);
    }
    
    public List<Showtime> getAvailableShowtimes() {
        return showtimeRepository.findAvailableShowtimes(LocalDateTime.now());
    }
    
    public void updateAvailableSeats(Long showtimeId, int seatsBooked) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
            .orElseThrow(() -> new RuntimeException("Showtime not found"));
        showtime.setAvailableSeats(showtime.getAvailableSeats() - seatsBooked);
        showtimeRepository.save(showtime);
    }
}

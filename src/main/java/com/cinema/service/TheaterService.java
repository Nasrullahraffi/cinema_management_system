package com.cinema.service;

import com.cinema.model.Theater;
import com.cinema.repository.TheaterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TheaterService {
    
    @Autowired
    private TheaterRepository theaterRepository;
    
    public List<Theater> getAllTheaters() {
        return theaterRepository.findAll();
    }
    
    public List<Theater> getActiveTheaters() {
        return theaterRepository.findByIsActiveTrue();
    }
    
    public Optional<Theater> getTheaterById(Long id) {
        return theaterRepository.findById(id);
    }
    
    public Theater createTheater(Theater theater) {
        // Auto-calculate rows and seatsPerRow if not provided
        if (theater.getRows() == null && theater.getSeatsPerRow() == null && theater.getTotalSeats() != null) {
            int totalSeats = theater.getTotalSeats();
            int seatsPerRow = 10; // Default seats per row
            int rows = (int) Math.ceil((double) totalSeats / seatsPerRow);
            theater.setRows(rows);
            theater.setSeatsPerRow(seatsPerRow);
        }
        return theaterRepository.save(theater);
    }
    
    public Theater updateTheater(Long id, Theater theaterDetails) {
        Theater theater = theaterRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Theater not found with id: " + id));
        
        theater.setName(theaterDetails.getName());
        theater.setTotalSeats(theaterDetails.getTotalSeats());
        theater.setRows(theaterDetails.getRows());
        theater.setSeatsPerRow(theaterDetails.getSeatsPerRow());
        theater.setTheaterType(theaterDetails.getTheaterType());
        theater.setHasThreeD(theaterDetails.isHasThreeD());
        theater.setHasImax(theaterDetails.isHasImax());
        
        return theaterRepository.save(theater);
    }
    
    public void deleteTheater(Long id) {
        Theater theater = theaterRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Theater not found with id: " + id));
        theater.setActive(false);
        theaterRepository.save(theater);
    }
    
    public List<Theater> getTheatersByType(Theater.TheaterType type) {
        return theaterRepository.findByTheaterType(type);
    }
    
    public List<Theater> get3DTheaters() {
        return theaterRepository.findByHasThreeDTrue();
    }
    
    public List<Theater> getImaxTheaters() {
        return theaterRepository.findByHasImaxTrue();
    }
}

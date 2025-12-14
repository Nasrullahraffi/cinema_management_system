package com.cinema.repository;

import com.cinema.model.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TheaterRepository extends JpaRepository<Theater, Long> {
    
    List<Theater> findByIsActiveTrue();
    
    List<Theater> findByTheaterType(Theater.TheaterType theaterType);
    
    List<Theater> findByHasThreeDTrue();
    
    List<Theater> findByHasImaxTrue();
    
    List<Theater> findByTotalSeatsGreaterThanEqual(Integer minSeats);
}

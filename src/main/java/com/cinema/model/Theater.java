package com.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "theaters")
public class Theater {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Theater name is required")
    @Column(nullable = false)
    private String name;
    
    @NotNull(message = "Total seats is required")
    @Positive(message = "Total seats must be positive")
    private Integer totalSeats;
    
    private Integer rows;
    
    private Integer seatsPerRow;
    
    @Enumerated(EnumType.STRING)
    private TheaterType theaterType = TheaterType.STANDARD;
    
    private boolean hasThreeD = false;
    
    private boolean hasImax = false;
    
    private boolean isActive = true;
    
    @OneToMany(mappedBy = "theater", cascade = CascadeType.ALL)
    private List<Showtime> showtimes = new ArrayList<>();
    
    public enum TheaterType {
        STANDARD, VIP, IMAX, DOLBY
    }
    
    // Constructors
    public Theater() {}
    
    public Theater(String name, Integer totalSeats) {
        this.name = name;
        this.totalSeats = totalSeats;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }
    
    public Integer getRows() { return rows; }
    public void setRows(Integer rows) { this.rows = rows; }
    
    public Integer getSeatsPerRow() { return seatsPerRow; }
    public void setSeatsPerRow(Integer seatsPerRow) { this.seatsPerRow = seatsPerRow; }
    
    public TheaterType getTheaterType() { return theaterType; }
    public void setTheaterType(TheaterType theaterType) { this.theaterType = theaterType; }
    
    public boolean isHasThreeD() { return hasThreeD; }
    public void setHasThreeD(boolean hasThreeD) { this.hasThreeD = hasThreeD; }
    
    public boolean isHasImax() { return hasImax; }
    public void setHasImax(boolean hasImax) { this.hasImax = hasImax; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public List<Showtime> getShowtimes() { return showtimes; }
    public void setShowtimes(List<Showtime> showtimes) { this.showtimes = showtimes; }
}

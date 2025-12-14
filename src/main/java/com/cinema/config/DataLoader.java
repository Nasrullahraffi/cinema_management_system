package com.cinema.config;

import com.cinema.model.*;
import com.cinema.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private TheaterRepository theaterRepository;
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Only load data if database is empty
        if (movieRepository.count() > 0) {
            return;
        }
        
        System.out.println("Loading sample data...");
        
        // Create Movies
        Movie movie1 = new Movie("The Dark Knight", 
            "When the menace known as the Joker wreaks havoc on Gotham, Batman must accept one of the greatest psychological tests of his ability to fight injustice.",
            152, "Action");
        movie1.setDirector("Christopher Nolan");
        movie1.setCast("Christian Bale, Heath Ledger, Aaron Eckhart");
        movie1.setLanguage("English");
        movie1.setRating("PG-13");
        movie1.setReleaseDate(LocalDate.of(2008, 7, 18));
        movieRepository.save(movie1);
        
        Movie movie2 = new Movie("Inception", 
            "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
            148, "Sci-Fi");
        movie2.setDirector("Christopher Nolan");
        movie2.setCast("Leonardo DiCaprio, Joseph Gordon-Levitt, Ellen Page");
        movie2.setLanguage("English");
        movie2.setRating("PG-13");
        movie2.setReleaseDate(LocalDate.of(2010, 7, 16));
        movieRepository.save(movie2);
        
        Movie movie3 = new Movie("Interstellar", 
            "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
            169, "Sci-Fi");
        movie3.setDirector("Christopher Nolan");
        movie3.setCast("Matthew McConaughey, Anne Hathaway, Jessica Chastain");
        movie3.setLanguage("English");
        movie3.setRating("PG-13");
        movie3.setReleaseDate(LocalDate.of(2014, 11, 7));
        movieRepository.save(movie3);
        
        Movie movie4 = new Movie("The Avengers", 
            "Earth's mightiest heroes must come together and learn to fight as a team to stop Loki.",
            143, "Action");
        movie4.setDirector("Joss Whedon");
        movie4.setCast("Robert Downey Jr., Chris Evans, Scarlett Johansson");
        movie4.setLanguage("English");
        movie4.setRating("PG-13");
        movie4.setReleaseDate(LocalDate.of(2012, 5, 4));
        movieRepository.save(movie4);
        
        Movie movie5 = new Movie("Parasite", 
            "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan.",
            132, "Drama");
        movie5.setDirector("Bong Joon-ho");
        movie5.setCast("Song Kang-ho, Lee Sun-kyun, Cho Yeo-jeong");
        movie5.setLanguage("Korean");
        movie5.setRating("R");
        movie5.setReleaseDate(LocalDate.of(2019, 5, 30));
        movieRepository.save(movie5);
        
        // Create Theaters
        Theater theater1 = new Theater("Theater 1 - Standard", 100);
        theater1.setRows(10);
        theater1.setSeatsPerRow(10);
        theater1.setTheaterType(Theater.TheaterType.STANDARD);
        theaterRepository.save(theater1);
        
        Theater theater2 = new Theater("Theater 2 - VIP", 50);
        theater2.setRows(5);
        theater2.setSeatsPerRow(10);
        theater2.setTheaterType(Theater.TheaterType.VIP);
        theaterRepository.save(theater2);
        
        Theater theater3 = new Theater("Theater 3 - IMAX", 200);
        theater3.setRows(20);
        theater3.setSeatsPerRow(10);
        theater3.setTheaterType(Theater.TheaterType.IMAX);
        theater3.setHasImax(true);
        theater3.setHasThreeD(true);
        theaterRepository.save(theater3);
        
        Theater theater4 = new Theater("Theater 4 - 3D", 80);
        theater4.setRows(8);
        theater4.setSeatsPerRow(10);
        theater4.setTheaterType(Theater.TheaterType.STANDARD);
        theater4.setHasThreeD(true);
        theaterRepository.save(theater4);
        
        // Create Showtimes (for next 7 days)
        LocalDateTime baseTime = LocalDateTime.now().withHour(10).withMinute(0).withSecond(0).withNano(0);
        
        // Movie 1 showtimes
        createShowtime(movie1, theater1, baseTime, new BigDecimal("12.00"));
        createShowtime(movie1, theater1, baseTime.plusHours(3), new BigDecimal("12.00"));
        createShowtime(movie1, theater2, baseTime.plusHours(5), new BigDecimal("20.00"));
        createShowtime(movie1, theater3, baseTime.plusDays(1), new BigDecimal("18.00"));
        
        // Movie 2 showtimes
        createShowtime(movie2, theater2, baseTime.plusHours(1), new BigDecimal("20.00"));
        createShowtime(movie2, theater3, baseTime.plusHours(4), new BigDecimal("18.00"));
        createShowtime(movie2, theater1, baseTime.plusDays(1).plusHours(2), new BigDecimal("12.00"));
        
        // Movie 3 showtimes
        createShowtime(movie3, theater3, baseTime.plusHours(2), new BigDecimal("18.00"));
        createShowtime(movie3, theater1, baseTime.plusDays(1).plusHours(5), new BigDecimal("12.00"));
        createShowtime(movie3, theater2, baseTime.plusDays(2), new BigDecimal("20.00"));
        
        // Movie 4 showtimes
        createShowtime(movie4, theater4, baseTime, new BigDecimal("15.00"));
        createShowtime(movie4, theater1, baseTime.plusHours(6), new BigDecimal("12.00"));
        createShowtime(movie4, theater3, baseTime.plusDays(1).plusHours(3), new BigDecimal("18.00"));
        
        // Movie 5 showtimes
        createShowtime(movie5, theater1, baseTime.plusHours(8), new BigDecimal("12.00"));
        createShowtime(movie5, theater2, baseTime.plusDays(1).plusHours(6), new BigDecimal("20.00"));
        
        // Create Sample Customers
        Customer customer1 = new Customer("John Doe", "john.doe@email.com");
        customer1.setPhone("555-0101");
        customer1.setAddress("123 Main St, City");
        customer1.setLoyaltyPoints(150);
        customerRepository.save(customer1);
        
        Customer customer2 = new Customer("Jane Smith", "jane.smith@email.com");
        customer2.setPhone("555-0102");
        customer2.setAddress("456 Oak Ave, Town");
        customer2.setLoyaltyPoints(750);
        customer2.setMembershipType(Customer.MembershipType.SILVER);
        customerRepository.save(customer2);
        
        Customer customer3 = new Customer("Bob Wilson", "bob.wilson@email.com");
        customer3.setPhone("555-0103");
        customer3.setAddress("789 Pine Rd, Village");
        customer3.setLoyaltyPoints(2500);
        customer3.setMembershipType(Customer.MembershipType.GOLD);
        customerRepository.save(customer3);
        
        Customer customer4 = new Customer("Alice Brown", "alice.brown@email.com");
        customer4.setPhone("555-0104");
        customer4.setAddress("321 Elm St, Metro");
        customer4.setLoyaltyPoints(5500);
        customer4.setMembershipType(Customer.MembershipType.PLATINUM);
        customerRepository.save(customer4);
        
        Customer customer5 = new Customer("Charlie Davis", "charlie.davis@email.com");
        customer5.setPhone("555-0105");
        customer5.setAddress("654 Maple Dr, Suburb");
        customerRepository.save(customer5);
        
        System.out.println("Sample data loaded successfully!");
        System.out.println("- 5 Movies");
        System.out.println("- 4 Theaters");
        System.out.println("- 15 Showtimes");
        System.out.println("- 5 Customers");
    }
    
    private void createShowtime(Movie movie, Theater theater, LocalDateTime startTime, BigDecimal price) {
        Showtime showtime = new Showtime(movie, theater, startTime, price);
        showtimeRepository.save(showtime);
    }
}

package com.cinema.controller;

import com.cinema.model.*;
import com.cinema.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class WebController {
    
    @Autowired
    private MovieService movieService;
    
    @Autowired
    private TheaterService theaterService;
    
    @Autowired
    private ShowtimeService showtimeService;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private ReportingService reportingService;
    
    // Home Page
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("movies", movieService.getActiveMovies());
        model.addAttribute("upcomingShowtimes", showtimeService.getAvailableShowtimes());
        model.addAttribute("dashboard", reportingService.getDashboardSummary());
        return "index";
    }
    
    // Movie Management
    @GetMapping("/movies")
    public String listMovies(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        return "movies/list";
    }
    
    @GetMapping("/movies/new")
    public String newMovieForm(Model model) {
        model.addAttribute("movie", new Movie());
        return "movies/form";
    }
    
    @PostMapping("/movies/save")
    public String saveMovie(@ModelAttribute Movie movie, RedirectAttributes redirectAttributes) {
        try {
            if (movie.getId() != null) {
                movieService.updateMovie(movie.getId(), movie);
                redirectAttributes.addFlashAttribute("success", "Movie updated successfully!");
            } else {
                movieService.createMovie(movie);
                redirectAttributes.addFlashAttribute("success", "Movie created successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/movies";
    }
    
    @GetMapping("/movies/edit/{id}")
    public String editMovieForm(@PathVariable Long id, Model model) {
        model.addAttribute("movie", movieService.getMovieById(id).orElse(new Movie()));
        return "movies/form";
    }
    
    @GetMapping("/movies/delete/{id}")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            movieService.deleteMovie(id);
            redirectAttributes.addFlashAttribute("success", "Movie deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/movies";
    }
    
    // Theater Management
    @GetMapping("/theaters")
    public String listTheaters(Model model) {
        model.addAttribute("theaters", theaterService.getAllTheaters());
        return "theaters/list";
    }
    
    @GetMapping("/theaters/new")
    public String newTheaterForm(Model model) {
        model.addAttribute("theater", new Theater());
        model.addAttribute("theaterTypes", Theater.TheaterType.values());
        return "theaters/form";
    }
    
    @PostMapping("/theaters/save")
    public String saveTheater(@ModelAttribute Theater theater, RedirectAttributes redirectAttributes) {
        try {
            if (theater.getId() != null) {
                theaterService.updateTheater(theater.getId(), theater);
                redirectAttributes.addFlashAttribute("success", "Theater updated successfully!");
            } else {
                theaterService.createTheater(theater);
                redirectAttributes.addFlashAttribute("success", "Theater created successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/theaters";
    }
    
    @GetMapping("/theaters/edit/{id}")
    public String editTheaterForm(@PathVariable Long id, Model model) {
        model.addAttribute("theater", theaterService.getTheaterById(id).orElse(new Theater()));
        model.addAttribute("theaterTypes", Theater.TheaterType.values());
        return "theaters/form";
    }
    
    @GetMapping("/theaters/delete/{id}")
    public String deleteTheater(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            theaterService.deleteTheater(id);
            redirectAttributes.addFlashAttribute("success", "Theater deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/theaters";
    }
    
    // Showtime Management
    @GetMapping("/showtimes")
    public String listShowtimes(Model model) {
        model.addAttribute("showtimes", showtimeService.getAllShowtimes());
        return "showtimes/list";
    }
    
    @GetMapping("/showtimes/new")
    public String newShowtimeForm(Model model) {
        model.addAttribute("movies", movieService.getActiveMovies());
        model.addAttribute("theaters", theaterService.getActiveTheaters());
        return "showtimes/form";
    }
    
    @PostMapping("/showtimes/save")
    public String saveShowtime(@RequestParam Long movieId,
                               @RequestParam Long theaterId,
                               @RequestParam String startTime,
                               @RequestParam BigDecimal price,
                               RedirectAttributes redirectAttributes) {
        try {
            Showtime showtime = new Showtime();
            showtime.setStartTime(LocalDateTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            showtime.setPrice(price);
            showtimeService.createShowtime(movieId, theaterId, showtime);
            redirectAttributes.addFlashAttribute("success", "Showtime created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/showtimes";
    }
    
    @GetMapping("/showtimes/delete/{id}")
    public String deleteShowtime(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            showtimeService.deleteShowtime(id);
            redirectAttributes.addFlashAttribute("success", "Showtime deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/showtimes";
    }
    
    // Customer Management
    @GetMapping("/customers")
    public String listCustomers(Model model) {
        model.addAttribute("customers", customerService.getAllCustomers());
        return "customers/list";
    }
    
    @GetMapping("/customers/new")
    public String newCustomerForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("membershipTypes", Customer.MembershipType.values());
        return "customers/form";
    }
    
    @PostMapping("/customers/save")
    public String saveCustomer(@ModelAttribute Customer customer, RedirectAttributes redirectAttributes) {
        try {
            if (customer.getId() != null) {
                customerService.updateCustomer(customer.getId(), customer);
                redirectAttributes.addFlashAttribute("success", "Customer updated successfully!");
            } else {
                customerService.createCustomer(customer);
                redirectAttributes.addFlashAttribute("success", "Customer created successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/customers";
    }
    
    @GetMapping("/customers/edit/{id}")
    public String editCustomerForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.getCustomerById(id).orElse(new Customer()));
        model.addAttribute("membershipTypes", Customer.MembershipType.values());
        return "customers/form";
    }
    
    @GetMapping("/customers/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("success", "Customer deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/customers";
    }
    
    // Booking Management
    @GetMapping("/bookings")
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "bookings/list";
    }
    
    @GetMapping("/bookings/new")
    public String newBookingForm(Model model) {
        model.addAttribute("customers", customerService.getActiveCustomers());
        model.addAttribute("showtimes", showtimeService.getAvailableShowtimes());
        return "bookings/form";
    }
    
    @PostMapping("/bookings/save")
    public String saveBooking(@RequestParam Long customerId,
                              @RequestParam Long showtimeId,
                              @RequestParam Integer numberOfSeats,
                              @RequestParam(required = false) String seatNumbers,
                              RedirectAttributes redirectAttributes) {
        try {
            Booking booking = bookingService.createBooking(customerId, showtimeId, numberOfSeats, seatNumbers);
            redirectAttributes.addFlashAttribute("success", 
                "Booking created! Reference: " + booking.getBookingReference());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/bookings";
    }
    
    @GetMapping("/bookings/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/bookings";
    }
    
    // Payment Processing
    @GetMapping("/payments")
    public String listPayments(Model model) {
        model.addAttribute("payments", paymentService.getAllPayments());
        return "payments/list";
    }
    
    @GetMapping("/payments/process/{bookingId}")
    public String showPaymentForm(@PathVariable Long bookingId, Model model) {
        model.addAttribute("booking", bookingService.getBookingById(bookingId).orElse(null));
        model.addAttribute("paymentMethods", Payment.PaymentMethod.values());
        return "payments/form";
    }
    
    @PostMapping("/payments/process")
    public String processPayment(@RequestParam Long bookingId,
                                  @RequestParam String paymentMethod,
                                  @RequestParam(required = false) String cardLastFour,
                                  RedirectAttributes redirectAttributes) {
        try {
            Payment.PaymentMethod method = Payment.PaymentMethod.valueOf(paymentMethod);
            Payment payment = paymentService.processPayment(bookingId, method, cardLastFour);
            redirectAttributes.addFlashAttribute("success", 
                "Payment processed! Transaction ID: " + payment.getTransactionId());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/payments";
    }
    
    // Reports
    @GetMapping("/reports")
    public String showReports(Model model) {
        model.addAttribute("dashboard", reportingService.getDashboardSummary());
        model.addAttribute("customerAnalytics", reportingService.getCustomerAnalytics());
        model.addAttribute("paymentAnalysis", reportingService.getPaymentMethodAnalysis());
        model.addAttribute("topMovies", reportingService.getTopMoviesByRevenue(5));
        return "reports/dashboard";
    }
}

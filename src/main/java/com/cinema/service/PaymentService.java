package com.cinema.service;

import com.cinema.model.Booking;
import com.cinema.model.Payment;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private CustomerService customerService;
    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
    
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }
    
    public Optional<Payment> getPaymentByTransactionId(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId);
    }
    
    public Optional<Payment> getPaymentByBookingId(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }
    
    public Payment processPayment(Long bookingId, Payment.PaymentMethod paymentMethod, String cardLastFour) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Check if payment already exists
        Optional<Payment> existingPayment = paymentRepository.findByBookingId(bookingId);
        if (existingPayment.isPresent() && existingPayment.get().getStatus() == Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Payment already completed for this booking");
        }
        
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getFinalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setCardLastFourDigits(cardLastFour);
        
        // Simulate payment processing
        boolean paymentSuccess = simulatePaymentProcessing(paymentMethod, booking.getFinalAmount());
        
        if (paymentSuccess) {
            payment.completePayment();
            
            // Update booking status
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
            
            // Add loyalty points to customer (1 point per dollar spent)
            int points = booking.getFinalAmount().intValue();
            customerService.addLoyaltyPoints(booking.getCustomer().getId(), points);
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setRemarks("Payment processing failed");
        }
        
        return paymentRepository.save(payment);
    }
    
    private boolean simulatePaymentProcessing(Payment.PaymentMethod method, BigDecimal amount) {
        // Simulate payment gateway - always returns true for demo
        // In production, this would integrate with actual payment gateway
        return true;
    }
    
    public Payment refundPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Only completed payments can be refunded");
        }
        
        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setRemarks("Refund processed on " + LocalDateTime.now());
        
        // Cancel the booking
        Booking booking = payment.getBooking();
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        
        return paymentRepository.save(payment);
    }
    
    public List<Payment> getPaymentsByStatus(Payment.PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }
    
    public List<Payment> getPaymentsByMethod(Payment.PaymentMethod method) {
        return paymentRepository.findByPaymentMethod(method);
    }
    
    public List<Payment> getPaymentsByDateRange(LocalDateTime start, LocalDateTime end) {
        return paymentRepository.findByDateRange(start, end);
    }
    
    public BigDecimal getTotalRevenue(LocalDateTime start, LocalDateTime end) {
        BigDecimal revenue = paymentRepository.calculateTotalRevenue(start, end);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }
}

package com.cinema.service;

import com.cinema.model.Customer;
import com.cinema.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    public List<Customer> getActiveCustomers() {
        return customerRepository.findByIsActiveTrue();
    }
    
    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }
    
    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
    
    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new RuntimeException("Customer with this email already exists");
        }
        return customerRepository.save(customer);
    }
    
    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        
        customer.setName(customerDetails.getName());
        customer.setPhone(customerDetails.getPhone());
        customer.setAddress(customerDetails.getAddress());
        
        // Don't allow email change if it conflicts with existing email
        if (!customer.getEmail().equals(customerDetails.getEmail())) {
            if (customerRepository.existsByEmail(customerDetails.getEmail())) {
                throw new RuntimeException("Email already in use by another customer");
            }
            customer.setEmail(customerDetails.getEmail());
        }
        
        return customerRepository.save(customer);
    }
    
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        customer.setActive(false);
        customerRepository.save(customer);
    }
    
    public List<Customer> searchCustomers(String keyword) {
        return customerRepository.searchCustomers(keyword);
    }
    
    public List<Customer> getCustomersByMembership(Customer.MembershipType type) {
        return customerRepository.findByMembershipType(type);
    }
    
    public void addLoyaltyPoints(Long customerId, int points) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.addLoyaltyPoints(points);
        customerRepository.save(customer);
    }
    
    public List<Customer> getTopCustomers(int minPoints) {
        return customerRepository.findTopCustomers(minPoints);
    }
}

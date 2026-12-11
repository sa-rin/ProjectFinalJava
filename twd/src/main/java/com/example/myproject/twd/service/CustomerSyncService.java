package com.example.myproject.twd.service;

import com.example.myproject.twd.entity.Customer;
import com.example.myproject.twd.entity.Order;
import com.example.myproject.twd.entity.User;
import com.example.myproject.twd.repository.CustomerRepository;
import com.example.myproject.twd.repository.OrderRepository;
import com.example.myproject.twd.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CustomerSyncService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public CustomerSyncService(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Inserts or enriches a customer contact record keyed by case-insensitive email.
     */
    @Transactional
    public void upsertCustomer(
            String fullName,
            String email,
            String phoneNumber,
            String address,
            String city,
            boolean overwriteProfileFields) {
        if (email == null || email.isBlank()) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (normalizedEmail.endsWith("@localhost.invalid")) {
            return;
        }

        Customer customer = customerRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseGet(Customer::new);
        customer.setEmail(normalizedEmail);

        String trimmedName = trimToNull(fullName);
        if (trimmedName != null && (overwriteProfileFields || isBlank(customer.getFullName()))) {
            customer.setFullName(trimmedName);
        } else if (isBlank(customer.getFullName())) {
            customer.setFullName(normalizedEmail);
        }

        String trimmedPhone = trimToNull(phoneNumber);
        if (trimmedPhone != null && (overwriteProfileFields || isBlank(customer.getPhoneNumber()))) {
            customer.setPhoneNumber(trimmedPhone);
        }

        String trimmedAddress = trimToNull(address);
        if (trimmedAddress != null && (overwriteProfileFields || isBlank(customer.getAddress()))) {
            customer.setAddress(trimmedAddress);
        }

        String trimmedCity = trimToNull(city);
        if (trimmedCity != null && (overwriteProfileFields || isBlank(customer.getCity()))) {
            customer.setCity(trimmedCity);
        }

        customerRepository.save(customer);
    }

    /**
     * Backfills missing customer records from registered non-admin users and orders.
     */
    @Transactional
    public void syncExistingCustomers() {
        for (User user : userRepository.findAll()) {
            if ("ROLE_ADMIN".equalsIgnoreCase(user.getRole())) {
                continue;
            }
            String displayName = !isBlank(user.getFullName()) ? user.getFullName() : user.getUsername();
            upsertCustomer(displayName, user.getEmail(), user.getPhoneNumber(), null, null, false);
        }

        for (Order order : orderRepository.findAll()) {
            upsertCustomer(
                    order.getCustomerName(),
                    order.getEmail(),
                    order.getPhoneNumber(),
                    order.getAddress(),
                    order.getCity(),
                    false);
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

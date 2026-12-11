package com.example.myproject.twd.service;

import com.example.myproject.twd.entity.Customer;
import com.example.myproject.twd.entity.Order;
import com.example.myproject.twd.entity.User;
import com.example.myproject.twd.repository.CustomerRepository;
import com.example.myproject.twd.repository.OrderRepository;
import com.example.myproject.twd.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerSyncServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private CustomerSyncService customerSyncService;

    @Test
    void syncExistingCustomersCreatesRecordsFromNonAdminUsersAndOrders() {
        User admin = new User("admin", "admin@example.com", "encoded");
        admin.setRole("ROLE_ADMIN");

        User customerUser = new User("rin", "Rin@Example.com", "encoded");
        customerUser.setRole("ROLE_USER");
        customerUser.setFullName("Rin Buyer");
        customerUser.setPhoneNumber("012345678");

        Order order = new Order();
        order.setCustomerName("Rin Buyer");
        order.setEmail("rin@example.com");
        order.setPhoneNumber("012345678");
        order.setAddress("123 Main St");
        order.setCity("Phnom Penh");

        Customer existing = new Customer();
        existing.setFullName("Rin Buyer");
        existing.setEmail("rin@example.com");
        existing.setPhoneNumber("012345678");

        when(userRepository.findAll()).thenReturn(List.of(admin, customerUser));
        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(customerRepository.findByEmailIgnoreCase("rin@example.com"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));

        customerSyncService.syncExistingCustomers();

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository, org.mockito.Mockito.times(2)).save(captor.capture());
        Customer enriched = captor.getAllValues().get(1);
        assertEquals("123 Main St", enriched.getAddress());
        assertEquals("Phnom Penh", enriched.getCity());
    }
}

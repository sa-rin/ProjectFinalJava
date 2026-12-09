package com.example.myproject.twd.service;

import com.example.myproject.twd.entity.User;
import com.example.myproject.twd.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void onlyAdminRolePassesAdminCheck() {
        User admin = new User();
        admin.setRole("ROLE_ADMIN");
        User customer = new User();
        customer.setRole("ROLE_USER");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(customer));

        assertTrue(userService.isAdmin("admin"));
        assertFalse(userService.isAdmin("customer"));
        assertFalse(userService.isAdmin(null));
    }
}

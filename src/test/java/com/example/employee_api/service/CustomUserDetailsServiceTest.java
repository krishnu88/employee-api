package com.example.employee_api.service;
import com.example.employee_api.entity.User;
import com.example.employee_api.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
//we would test 2 things ->user exists ; user does not exists
@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;
    //user exists
    @Test
    void shouldLoadUserByUsernameSuccessfully(){
        // Arrange: Create a database user
        User user = new User();
        user.setEmail("ram@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole("USER");
        //mock user repository
        when(userRepository.findByEmail("ram@gmail.com"))
                .thenReturn(Optional.of(user));
        UserDetails result=customUserDetailsService.loadUserByUsername("ram@gmail.com");
        //Assert
        assertEquals("ram@gmail.com", result.getUsername());
        assertEquals("encodedPassword", result.getPassword());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")));

    }
    //user does not exists
    @Test
    void shouldThrowExceptionWhenUserDoesNotExist(){
        String email = "unknown@gmail.com";
        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());
        UsernameNotFoundException ex=assertThrows( UsernameNotFoundException.class,()->customUserDetailsService.loadUserByUsername(email));
        assertEquals("username does not exists!", ex.getMessage());
    }
}

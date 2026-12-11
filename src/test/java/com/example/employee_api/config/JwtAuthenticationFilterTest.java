package com.example.employee_api.config;

import com.example.employee_api.service.CustomUserDetailsService;
import com.example.employee_api.service.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class JwtAuthenticationFilterTest {
    @Mock
    private JwtService jwtService;
    @Mock
    private CustomUserDetailsService userDetailsService;
    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @AfterEach
    void clearContext(){
        SecurityContextHolder.clearContext();
    }
    //Writing test case for the scenario when Authorization Header is missing
    @Test
    void shouldSkipAuthenticationWhenAuthorizationHeaderIsMissing() throws Exception {
        //Arrange
        //This gives us fake http responses and requests to track whether the request continued!
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();
        //Act
        jwtAuthenticationFilter.doFilterInternal(request,response,filterChain);
        //Assert
        //confirms the filter passed request forward
        assertNotNull(filterChain.getRequest());
        //confirms no authentication was created
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        //confirms no jwtservice method was called!
        verifyNoInteractions(jwtService);
        //confirms no userDetailsService is called!
        verifyNoInteractions(userDetailsService);
    }
    @Test
    void shouldSkipAuthenticationWhenAuthorizationHeaderIsNotBearer() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic abc123");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertNotNull(filterChain.getRequest());
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verifyNoInteractions(jwtService);
        verifyNoInteractions(userDetailsService);
    }
    //test case : Should authenticate user when JWT is valid
    @Test
    void shouldAuthenticateUserWhenTokenIsValid() throws Exception{

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();
        UserDetails userDetails = User.withUsername("test@example.com")
                .password("password")
                .roles("USER")
                .build();
        when(jwtService.extractUsername("valid-token"))
                .thenReturn("test@example.com");
        when(userDetailsService.loadUserByUsername("test@example.com"))
                .thenReturn(userDetails);
        when(jwtService.isTokenValid("valid-token",userDetails))
                .thenReturn(true);
        jwtAuthenticationFilter.doFilter(request, response, filterChain);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("test@example.com",
                SecurityContextHolder.getContext().getAuthentication().getName());
        //whther the user is authenticated or not
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());

        assertNotNull(filterChain.getRequest());

        verify(jwtService).extractUsername("valid-token");
        verify(userDetailsService).loadUserByUsername("test@example.com");
        verify(jwtService).isTokenValid("valid-token", userDetails);

    }
        //Invalid JWT validation (isTokenValid() returns false).
    //.doFilter() can throw checked exception ;java requires us to handle these checked execptions either using try-catch or declare them in method signature using throws keyword

    @Test
    void shouldNotAuthenticateUserWhenTokenIsInvalid() throws Exception{
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();
        UserDetails userDetails = User.withUsername("test@example.com")
                .password("password")
                .roles("USER")
                .build();
        when(jwtService.extractUsername("invalid-token"))
                .thenReturn("test@example.com");
        when(userDetailsService.loadUserByUsername("test@example.com"))
                .thenReturn(userDetails);
        when(jwtService.isTokenValid("invalid-token",userDetails))
                .thenReturn(false);
        jwtAuthenticationFilter.doFilter(request, response, filterChain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(filterChain.getRequest());
        //verify
        verify(jwtService).extractUsername("invalid-token");
        verify(userDetailsService).loadUserByUsername("test@example.com");
        verify(jwtService).isTokenValid("invalid-token", userDetails);
    }
}

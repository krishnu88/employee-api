package com.example.employee_api.controller;
import com.example.employee_api.repository.UserRepository;
import com.example.employee_api.service.JwtService;
import com.example.employee_api.service.RefreshTokenService;
import com.example.employee_api.entity.User;
import com.example.employee_api.dto.AuthResponse;
import com.example.employee_api.exception.InvalidRefreshTokenException;
import jakarta.servlet.ServletException;
import com.example.employee_api.dto.RefreshRequest;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.http.MediaType;

import java.util.Optional;
//        Code	Meaning
//        User	The type
//        User.class	Class information about User
//        new User()	Creates an actual object
//        user	Reference to that object
// Whenever you mock a dependency, you must define its behaviour if your test depends on its return value. Otherwise, Mockito returns default values such as null, 0, or false.
@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private RefreshTokenService refreshTokenService;
    @Test
    void shouldRegisterUserSuccessfully() throws Exception{
        //Arrange
        //user is not registered before
        when(userRepository.findByEmail("ram@gmail.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        //Act
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "email": "ram@gmail.com",
                                "password": "password123"
                            }
                            """))
        //asert
       .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully!"));
        //verify password encoder method encode is being called!
        verify(passwordEncoder).encode("password123");
        ArgumentCaptor <User> captor=ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture()); //check whether the object passed is actually of type User
        User savedUser = captor.getValue();

        assertEquals("ram@gmail.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals("USER", savedUser.getRole());

    }
    //test for email when it already exists in account
    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception{
        //create an already existing user
        User existingUser = new User();
        existingUser.setEmail("ram@gmail.com");
        existingUser.setPassword("encodedPassword");
        existingUser.setRole("USER");
        when(userRepository.findByEmail("ram@gmail.com"))
                .thenReturn(Optional.of(existingUser));
        //Act+Assert
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "email": "ram@gmail.com",
                                "password": "password123"
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(content().string("Email is already registered"));
        //verify that no new user was saved
        verify(userRepository,never()).save(any(User.class));
        verify(passwordEncoder,never()).encode(anyString());

    }
    //testing login api
    //testing login api with incorrect credentials first
    @Test
    void shouldReturnUnauthorizedWhenLoginCredentialsAreInvalid() throws Exception{
        //Arrange
        //whenever we do authentication of anyone,we get BadCredentialsException
        doThrow(new BadCredentialsException("Bad Credentials"))
                .when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        //Act + Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "email": "ram@gmail.com",
                          "password": "password123"
                        }
                        """)
        )
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid email or password")); //expected message
            verify(userRepository,never())
                    .findByEmail(anyString());
    }
    //testing login api with valid credentials
//      1. Authenticate the credentials.
//      2. Fetch the user from the database.
//      3. Generate an access token.
//      4. Extract the user ID and role from that token.
//      5. Generate a refresh token.
//      6. Construct AuthResponse.
//      7. Return HTTP 200 with all the relevant information.
    @Test
    void shouldSuccessfullyLoginUser() throws Exception{
        //Your controller only cares whether this call succeeds or throws an exception.
        //It doesn't use the returned Authentication object.
        //Therefore, Mockito's default null return is sufficient. No exception means authentication succeeds from the controller's perspective.
        //So that is why we don't configure when(authenticationManager)

        //Arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole("USER");
        //Authentication succeeds no exception is thrown
        String email=user.getEmail();
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        String accessToken="access-token";
        when(jwtService.generateToken(user))
                .thenReturn(accessToken);
        when(jwtService.extractRole(accessToken))
                .thenReturn("USER");
        when(jwtService.extractUserId(accessToken))
                .thenReturn(1L);
        String refreshToken="refresh-token";
        when(refreshTokenService.createRefreshToken(user))
                .thenReturn(refreshToken);
        //Act+Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "email": "ram@gmail.com",
                                "password": "password123"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(300))
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.email").value("ram@gmail.com"))
                .andExpect(jsonPath("$.user.role").value("USER"));
        //verify
        verify(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByEmail("ram@gmail.com");

        verify(jwtService).generateToken(user);

        verify(refreshTokenService).createRefreshToken(user);
    }
    //testing refresh api
    //1. Client sends an old access token and a refresh token.
    //2. Controller passes both tokens to refreshAccessToken().
    //3. RefreshTokenService validates the tokens and generates new ones.
    //4. Controller returns the resulting AuthResponse with HTTP 200.
    // Testing that new refreshtoken is generated is successfully
    @Test
    void shouldRefreshTokensSuccessfully() throws Exception{
        AuthResponse.UserInfo userInfo =
                new AuthResponse.UserInfo(
                        1L,
                        "ram@gmail.com",
                        "USER"
                );

        AuthResponse authResponse = new AuthResponse(
                HttpStatus.OK,
                "SUCCESS",
                "Login successful",
                "new-access-token",
                "new-refresh-token",
                userInfo);
        when(refreshTokenService.refreshAccessToken(
                "old-access-token",
                "old-refresh-token"
        )).thenReturn(authResponse);
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "accessToken": "old-access-token",
                                "refreshToken": "old-refresh-token"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken").value("new-refresh-token"))
                .andExpect(jsonPath("$.user.email").value("ram@gmail.com"));
    //verify
        verify(refreshTokenService).refreshAccessToken(
                "old-access-token",
                "old-refresh-token"
        );
    }
//Testing that new refreshtoken is generated is not genearted successfully when acessToken hasn't expired yet
    @Test
    void shouldRejectRefreshWhenTokenIsInvalid() throws Exception{
        //doThrow() simulates the service rejecting the refresh token.
        doThrow(new InvalidRefreshTokenException("Invalid refresh token"))
                .when(refreshTokenService)
                .refreshAccessToken(
                        "old-access-token",
                        "invalid-refresh-token"
                );

        // Act + Assert

            mockMvc.perform(post("/api/auth/refresh")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "accessToken": "old-access-token",
                            "refreshToken": "invalid-refresh-token"
                        }
                        """))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message")
                            .value("Invalid refresh token"));

        verify(refreshTokenService).refreshAccessToken(
                "old-access-token",
                "invalid-refresh-token"
        );
    }
}

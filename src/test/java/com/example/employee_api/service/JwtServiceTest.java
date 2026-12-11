package com.example.employee_api.service;

import com.example.employee_api.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.core.userdetails.UserDetails;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {
    private SecretKey getTestSigningKey() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901"
                        .getBytes(StandardCharsets.UTF_8)
        );

        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );
    }
    //we create real object we would'nt mock it as we want to test its real functionality.
    private JwtService jwtService;
    //we want to execute this method before every test method
    @BeforeEach
    void setUp(){
        jwtService=new JwtService();
        //create a secret key only for testing instead of injecting real secret-key
        String secret= Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901"
                .getBytes(StandardCharsets.UTF_8)
        );
        //inject secret key manually
        ReflectionTestUtils.setField(jwtService,"secretKey",secret);
    }
    @Test
    void shouldGenerateToken(){
        //Arrange
        User user=new User();
        user.setEmail("ram@fgmail.com");
        user.setId(1L);
        user.setRole("USER");
        //Act
        String token=jwtService.generateToken(user);
        assertNotNull(token);
        assertEquals(3, token.split("\\.").length);
    }
    @Test
    void shouldExtractUsername(){
        //Arrange
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");
        String token=jwtService.generateToken(user);
        String username=jwtService.extractUsername(token);
        assertEquals("ram@gmail.com",username);
    }
    @Test
    void shouldExtractUserId(){
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");
        String token=jwtService.generateToken(user);
        Long userId=jwtService.extractUserId(token);
        assertEquals(1L,userId);
    }
    @Test
    void shouldExtractRole(){
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");
        String token=jwtService.generateToken(user);
        String role=jwtService.extractRole(token);
        assertEquals("USER",role);
    }

    @Test
    void shouldReturnTrueWhenTokenIsValid() {

        // Arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");

        String token = jwtService.generateToken(user);

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("ram@gmail.com")
                .password("password")
                .roles("USER")
                .build();

        // Act
        Boolean result = jwtService.isTokenValid(token, userDetails);

        // Assert
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenUsernameDoesNotMatch() {

        // Arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");

        String token = jwtService.generateToken(user);

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("shyam@gmail.com")
                .password("password")
                .roles("USER")
                .build();

        // Act
        Boolean result = jwtService.isTokenValid(token, userDetails);

        // Assert
        assertFalse(result);
    }
    //token has not expired
    @Test
    void shouldReturnFalseWhenTokenIsNotExpired() {

        // Arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");

        String token = jwtService.generateToken(user);

        // Act
        Boolean result = jwtService.isTokenExpired(token);

        // Assert
        assertFalse(result);
    }
    //token has expired

    @Test
    void shouldReturnTrueWhenTokenIsExpired() {

        // Arrange
        long currentTime = System.currentTimeMillis();

        String expiredToken = Jwts.builder()
                .subject("ram@gmail.com")
                .issuedAt(new Date(currentTime - 10000))
                .expiration(new Date(currentTime - 5000))
                //since getSignInKey method is private
                .signWith(getTestSigningKey())
                .compact();

        // Act
        Boolean result = jwtService.isTokenExpired(expiredToken);

        // Assert
        assertTrue(result);
    }
    @Test
    void shouldExtractClaimsFromExpiredToken() {
        long currentTime = System.currentTimeMillis();

        String expiredToken = Jwts.builder()
                .subject("ram@gmail.com")
                .claim("userId", 1L)
                .claim("role", "USER")
                .issuedAt(new Date(currentTime - 10000))
                .expiration(new Date(currentTime - 5000))
                .signWith(getTestSigningKey())
                .compact();

        Claims claims = jwtService.extractClaimsFromExpiredToken(expiredToken);

        assertEquals("ram@gmail.com", claims.getSubject());
        assertEquals(1, claims.get("userId", Integer.class));
        assertEquals("USER", claims.get("role", String.class));
    }
}

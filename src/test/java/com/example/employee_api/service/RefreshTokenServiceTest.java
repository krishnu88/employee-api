package com.example.employee_api.service;
import com.example.employee_api.entity.RefreshToken;
import com.example.employee_api.entity.User;
import com.example.employee_api.exception.InvalidRefreshTokenException;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;
import com.example.employee_api.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import io.jsonwebtoken.Claims;
import com.example.employee_api.dto.AuthResponse;

import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

//alows us to use mockito and its annotations in our class
@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private JwtService jwtService;
    //will create object and inject mock dependencies in its construtor
    @InjectMocks
    private RefreshTokenService refreshTokenService;
    @Test
    void shouldGenerateRefreshToken(){
        String refreshToken=refreshTokenService.generateRefreshToken();
        assertNotNull(refreshToken);
        assertEquals(43,refreshToken.length());
        assertTrue(refreshToken.matches("[A-Za-z0-9_-]+"));
    }
    //checking whether token is hashed or not
    @Test
    void shouldHashRefreshToken(){
            String token="HelloRefreshToken";
            String hashedToken=refreshTokenService.hashToken(token);
            assertNotNull(hashedToken);
            assertEquals(44,hashedToken.length());
    }
    // swe are using sha-256 for hashing ;and it is deterministic in nature;so its the test for the same.
    @Test
    void shouldGenerateSameHashForSameToken(){

        String token="HelloRefreshToken";
        String hashedToken1=refreshTokenService.hashToken(token);
        String hashedToken2=refreshTokenService.hashToken(token);
        assertEquals(hashedToken1,hashedToken2);

    }
    //Testing createRefreshToken
        //we need to test 4 things token is created,is hashed,is stored in db,original token is returned to client
    @Test
    void shouldCreateRefreshToken(){
        User user=new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");
        String rawToken=refreshTokenService.createRefreshToken(user);
        //since we have mocked our RefreshTokenRepository, so we need to check that what exactly our service is trying to save.
        //think of argumentcaptor as a small container that is used to capture objects
        //I want to capture argument of type RefreshToken
        ArgumentCaptor<RefreshToken> captor=ArgumentCaptor.forClass(RefreshToken.class);
        //capture the object passed to save()
        verify(refreshTokenRepository) //check that save() was called and RefreshToken object was captured!
                .save(captor.capture());
        //without ArgumentCapacitor we could verify whether save() was called but not able to verify what it actually tried to save?
        //retrieve the captured object
        RefreshToken savedToken=captor.getValue();
        assertNotNull(rawToken);
        assertEquals(user, savedToken.getUser());
        assertEquals(refreshTokenService.hashToken(rawToken), savedToken.getTokenHash());
        //check was the token initially marked as not revoked?
        assertFalse(savedToken.isRevoked());
        assertTrue(savedToken.getExpiryDate().isAfter(LocalDateTime.now()));

    }
    //test for checkRefreshToken
    //first we test that token exists in db,hasn't expired and hasn't been revoked
    @Test
    void shouldReturnRefreshToken(){
        String rawtoken="HelloRefreshToken";
        String hashToken=refreshTokenService.hashToken(rawtoken);
        //creating structure of RefreshToken
        RefreshToken refreshToken=new RefreshToken();
        refreshToken.setRevoked(false);
        refreshToken.setTokenHash(hashToken);
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        when(refreshTokenRepository.findByTokenHash(hashToken))
                .thenReturn(Optional.of(refreshToken));
        RefreshToken result=refreshTokenService.checkRefreshToken(rawtoken);
        assertNotNull(result);
        //This checks that the returned object is the exact same object we provided through Mockito.
        assertEquals(hashToken, result.getTokenHash());
        assertFalse(result.isRevoked());
    }
    //testing failure scenarios
    //token doesn't exist
    @Test
    void shouldThrowExceptionWhenTokenDoesNotExist(){
        String token="HelloRefreshToken";
        String hashToken=refreshTokenService.hashToken(token);
        when(refreshTokenRepository.findByTokenHash(hashToken))
                .thenReturn(Optional.empty());
        assertThrows(InvalidRefreshTokenException.class,()-> refreshTokenService.checkRefreshToken(token));
    }
    //token has been revoked
    @Test
    void shouldThrowExceptionWhenTokenHasBeenRevoked(){
        String token="HelloRefreshToken";
        String hashToken=refreshTokenService.hashToken(token);
        RefreshToken refreshToken=new RefreshToken();
        refreshToken.setTokenHash(hashToken);
        refreshToken.setRevoked(true);
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        when(refreshTokenRepository.findByTokenHash(hashToken))
                .thenReturn(Optional.of(refreshToken));
        assertThrows(InvalidRefreshTokenException.class,()->refreshTokenService.checkRefreshToken(token));

    }
    //token has expired
    @Test
    void shouldThrowExceptionWhenTokenIsExpired() {

        String rawToken = "expiredToken";
        String hashedToken = refreshTokenService.hashToken(rawToken);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(hashedToken);
        refreshToken.setRevoked(false);
        refreshToken.setExpiryDate(LocalDateTime.now().minusDays(1));

        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(InvalidRefreshTokenException.class, () ->
                refreshTokenService.checkRefreshToken(rawToken));
    }
    //testing  refreshAccessToken
//     1. Extracts the email from the expired access token.
//     2. Validates the refresh token using checkRefreshToken().
//     3. Checks whether both tokens belong to the same user.
//     4. Revokes the old refresh token.
//     5. Generates a new access token.
//     6. Generates and saves a new refresh token.
//     7. Returns an AuthResponse containing the new tokens and user information.
    //test scenarios we need
    //both tokens valid and belong to same user
    //token belong to different user
    //token has expired
    //token has been revoked
    //token is invalid or missing
    @Test
    void shouldRefreshAccessTokenSuccessfully() {
        //Arrange : Create a new User
        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");
        //create a existing refreshToken
        String rawToken="oldRefreshToken";
        RefreshToken oldRefreshToken=new RefreshToken();
        oldRefreshToken.setUser(user);
        oldRefreshToken.setRevoked(false);
        oldRefreshToken.setId(1L);
        oldRefreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        oldRefreshToken.setTokenHash(refreshTokenService.hashToken(rawToken));
        Claims claims = mock(Claims.class);
        when(jwtService.extractClaimsFromExpiredToken("oldAccessToken"))
                .thenReturn(claims);
        when(claims.getSubject())
                .thenReturn("ram@gmail.com");
        //mock the existing refresh token
        //"When the repository searches for this hash, return an Optional containing our oldRefreshToken object."
        when(refreshTokenRepository.findByTokenHash(
                refreshTokenService.hashToken(rawToken)))
                .thenReturn(Optional.of(oldRefreshToken));
        //mock generation of new access token
        when(jwtService.generateToken(user))
                .thenReturn("newAccessToken");
        //act
        AuthResponse result=refreshTokenService.refreshAccessToken("oldAccessToken",rawToken);
        //assert
        assertNotNull(result);
        assertTrue(oldRefreshToken.isRevoked());
        verify(jwtService)
                .extractClaimsFromExpiredToken("oldAccessToken");
        verify(refreshTokenRepository, times(2))
                .save(any(RefreshToken.class));
        assertEquals("newAccessToken", result.getAccessToken());
        assertNotNull(result.getRefreshToken());
        assertEquals("SUCCESS", result.getStatus());
    }
// access token and refresh token belong to differrent user!
    @Test
    void shouldThrowExceptionWhenTokensBelongToDifferentUser(){
        //Arrange : Create a new User
        User user = new User();
        String rawToken="oldRefreshToken";
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");
        //creating a OldRefreshToken
        RefreshToken oldRefreshToken=new RefreshToken();
        oldRefreshToken.setUser(user);
        oldRefreshToken.setRevoked(false);
        oldRefreshToken.setId(1L);
        oldRefreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        oldRefreshToken.setTokenHash(refreshTokenService.hashToken(rawToken));
        Claims claims = mock(Claims.class);
        when(jwtService.extractClaimsFromExpiredToken("oldAccessToken"))
                .thenReturn(claims);
        when(claims.getSubject())
                .thenReturn("Shyam@gmail.com");
        when(refreshTokenRepository.findByTokenHash(
                refreshTokenService.hashToken(rawToken)))
                .thenReturn(Optional.of(oldRefreshToken));
       assertThrows(InvalidRefreshTokenException.class,()->refreshTokenService.refreshAccessToken("oldAccessToken",rawToken));
    }
    //token has expired
    @Test
    void shouldThrowExceptionWhenTokenIsExpiredAndNotRefreshToken(){
        //Arrange : Create a new User
        User user = new User();
        String rawToken="oldRefreshToken";
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");
        //creating a OldRefreshToken
        RefreshToken oldRefreshToken=new RefreshToken();
        oldRefreshToken.setUser(user);
        oldRefreshToken.setRevoked(false);
        oldRefreshToken.setId(1L);
        oldRefreshToken.setExpiryDate(LocalDateTime.now().minusDays(1));
        oldRefreshToken.setTokenHash(refreshTokenService.hashToken(rawToken));
        Claims claims = mock(Claims.class);
        when(jwtService.extractClaimsFromExpiredToken("oldAccessToken"))
                .thenReturn(claims);
        when(claims.getSubject())
                .thenReturn("ram@gmail.com");
        when(refreshTokenRepository.findByTokenHash(
                refreshTokenService.hashToken(rawToken)))
                .thenReturn(Optional.of(oldRefreshToken));

        InvalidRefreshTokenException ex=assertThrows(InvalidRefreshTokenException.class,()->refreshTokenService.refreshAccessToken("oldAccessToken",rawToken));
        verify(jwtService).extractClaimsFromExpiredToken("oldAccessToken");
        verify(refreshTokenRepository,never()).save(any());
        verify(jwtService, never()).generateToken(any());

    }
    //token has been revoked!
    @Test
    void shouldThrowExceptionWhenRefreshTokenIsRevoked() {
        // Arrange
        String rawToken = "oldRefreshToken";
        String hashedToken = refreshTokenService.hashToken(rawToken);

        User user = new User();
        user.setId(1L);
        user.setEmail("ram@gmail.com");
        user.setRole("USER");

        RefreshToken revokedToken = new RefreshToken();
        revokedToken.setId(1L);
        revokedToken.setUser(user);
        revokedToken.setRevoked(true);                                   // the only problem
        revokedToken.setExpiryDate(LocalDateTime.now().plusDays(1));     // still valid by date
        revokedToken.setTokenHash(hashedToken);

        Claims claims = mock(Claims.class);
        when(jwtService.extractClaimsFromExpiredToken("oldAccessToken")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("ram@gmail.com");
        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(revokedToken));

        // Act + Assert
        InvalidRefreshTokenException ex = assertThrows(
                InvalidRefreshTokenException.class,
                () -> refreshTokenService.refreshAccessToken("oldAccessToken", rawToken));

        assertTrue(ex.getMessage().toLowerCase().contains("revoked"));

        verify(jwtService).extractClaimsFromExpiredToken("oldAccessToken");
        verify(refreshTokenRepository, never()).save(any());
        verify(jwtService, never()).generateToken(any());
    }
}

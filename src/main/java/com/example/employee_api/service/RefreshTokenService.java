package com.example.employee_api.service;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import java.time.LocalDateTime;

import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import com.example.employee_api.dto.AuthResponse;
import com.example.employee_api.entity.RefreshToken;
import com.example.employee_api.entity.User;
import com.example.employee_api.exception.InvalidRefreshTokenException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.employee_api.repository.RefreshTokenRepository;

//this class will do four main ops
//generate new refresh token
//hash the token using sha256 to store it securly
//validate the refresh token when new access token is requested from client
//revoke old refresh token during rotation or logouts
@Service
public class RefreshTokenService {
        private final RefreshTokenRepository refreshTokenRepository;
        private final JwtService jwtService;
        public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,JwtService jwtService){
            this.refreshTokenRepository=refreshTokenRepository;
            this.jwtService=jwtService;
        }

        //method to generate the random token
        public String generateRefreshToken(){
            byte[] randomBytes=new byte[32]; //creates an array that can hold 32 bytes
            //it is a java inbuilt class that helps us in creating random numbers
            SecureRandom secureRandom=new SecureRandom();
            //nextBytes() is a method provided by this class that fills array with random values
            //for example our array can contain [45,67,89,90 . . . etc] after calling it
            secureRandom.nextBytes(randomBytes);
            //Base64 is encoding not encryption
            return Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes);
        }
        //hash the created refreshToken
        //since we are throwing exception from createRefereshToken method so we need to handle that exception in its caller function.
        public String hashToken(String token) {

            try {
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

                byte[] hashedBytes = messageDigest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
                );

                return Base64.getEncoder().encodeToString(hashedBytes);

            } catch (Exception ex) {
                throw new IllegalStateException("Unable to hash refresh token", ex);
            }
        }
        //creates a record of table and saves it into refresh_tokens table
        public String createRefreshToken(User user){
            String rawToken=generateRefreshToken();
            String hashToken=hashToken(rawToken);
            RefreshToken refreshToken=new RefreshToken();
            refreshToken.setUser(user);
            refreshToken.setTokenHash(hashToken);
            refreshToken.setRevoked(false);
            refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
            refreshTokenRepository.save(refreshToken);
            //we would save hased token in db and return original token back to client
            return rawToken;

        }
        //validates refreshToken for three things: does token exist in DB,has token expired?,has token been revoked?
        public RefreshToken checkRefreshToken(String rawToken){
            //hashes the token recieved from client to check whether it exists in db or not?
                    String hashtoken=hashToken(rawToken);
                    //check hashedtoken in db
                    RefreshToken refreshToken=refreshTokenRepository
                    .findByTokenHash(hashtoken)
                    .orElseThrow(()->new InvalidRefreshTokenException("Invalid Refresh Token"));
                    if(refreshToken.isRevoked()){
                        throw new InvalidRefreshTokenException("Token has been revoked!");
                    }
                    if(refreshToken.getExpiryDate().isBefore(LocalDateTime.now())){
                        throw new InvalidRefreshTokenException("Refresh Token has expired");
                    }
                    return refreshToken;

        }
        //refresh token rotation
        @Transactional
        public AuthResponse refreshAccessToken(String oldAccessToken,String rawToken){
            Claims claims= jwtService.extractClaimsFromExpiredToken(oldAccessToken);
            String email=claims.getSubject();
// Once you've added these changes, we'll validate the refresh token and compare its associated user's email with the email extracted from the access token.
// This comparison is essential: otherwise, someone could send an expired access token belonging to one user and a valid refresh token belonging to another.
            //validate the incoming refreshToken
            RefreshToken oldToken=checkRefreshToken(rawToken);
            //revoke the old refresh token
            //get the user associated with old refresh token
            User user=oldToken.getUser();
            //we do this as a security check
            //user a and user b suppose there are two users one sends expired access token of user a and valid refresh token of user b
            //This prevents someone from combining tokens belonging to different users.
            if(!user.getEmail().equals(email)){
                throw new InvalidRefreshTokenException(
                        "Access token and refresh token belong to different users"
                );
            }
            oldToken.setRevoked(true);

            refreshTokenRepository.save(oldToken);
            //generate new access token
            String accessToken=jwtService.generateToken(user);
            //generate and store a new refresh token
            String refreshToken=createRefreshToken(user);
            //return both tokens
            //create userInfo object
            AuthResponse.UserInfo userInfo=new AuthResponse.UserInfo(user.getId(), user.getEmail(), user.getRole());
            HttpStatus statusCode = HttpStatus.OK;
            AuthResponse response=new AuthResponse( statusCode,
            "SUCCESS",
            "Token refreshed successfully",
            accessToken,
            refreshToken,
            userInfo
        );
        return response;
        }
}

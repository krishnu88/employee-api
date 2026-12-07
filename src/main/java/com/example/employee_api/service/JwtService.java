package com.example.employee_api.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.io.Decoders;
import com.example.employee_api.entity.User;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.security.core.userdetails.UserDetails;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Claims;

//Jwtservice will do the following things:
//Generate a token.
// Extract username from a token.
// Validate a token.
//process of converting secretkey to object to be used jjwt
//Base64 secret string

// Read from application.properties

// Decode Base64

// Convert encoded text into original bytes

// SecretKey object

// Ready for cryptographic signing

@Service 
public class JwtService {
    //reads jwt.secret from the file
    //@Value normally resolves against its configured properties like application.properties etc
    //@Value is used to inject configuration values into Spring-managed objects.
    @Value("${jwt.secret}") 
    private String secretKey;
    //method to get secret key object
    private SecretKey getSignInKey(){
        //here bytes is used because cryptographic ops work with bytes rather than plain strings
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        //this converts the byte array in cryptograhic secret key object that is suiatble for signing
        return Keys.hmacShaKeyFor(keyBytes);
    }
    //method to generate json web token
    //passing username inside generateToken method as we need token for each user and need to authenticate each user.
    //we do so as JWT must identify which user it belongs to!
    //since we need to store additional information about user as well we need whole user instead of only username
    public String generateToken(User user){
        long currentTime=System.currentTimeMillis();
        return Jwts.builder()
        .subject(user.getEmail())
        //claim method is used to pass additional information to payload
        .claim("userId",user.getId())
        .claim("role",user.getRole())
        .issuedAt(new Date(currentTime))
        .expiration(new Date(currentTime + 1000L * 60 * 5))
        .signWith(getSignInKey())
        .compact();
    }
    //compact() takes all the confurigation,constructs the jwt,signs it and returns the final token as String.

    //method to extract username from JWT
    public String extractUsername(String token){
        return Jwts.parser() //creates a JWT parser
                .verifyWith(getSignInKey()) //provides secret key to check the integrity of token by taking signature
                .build() //builds the parser
                .parseSignedClaims(token) //parses and verifies the signed JWT;also checks the expiry of token
                .getPayload()  //Extracts payload(claim) from JWT
                .getSubject(); //extracts subject(username,here username is email) from payload
                
    }
    //this method will determine whether a JWT can be trusted for the user making the request.
    //after extracting username and loading username from database,we need to check whether the name inside token matches the user we have loaded from database?
    //Has the token expired?This method also verifies expiration of token
    //Username comparison: Does this token belong to the user we're expecting?
    //Expiration check: Is this token still within its validity period?
    public Boolean isTokenValid(String token,UserDetails userdetails){
        final String username=extractUsername(token);
        return username.equals(userdetails.getUsername()) && !isTokenExpired(token);
    }

    public Boolean isTokenExpired(String token){
        //before method checks whether the expiry time is earlier than current time.
        //true means token has expired 
        //false means token hasn't expired
        try {
            return extractExpiration(token).before(new Date());
        }
        catch(ExpiredJwtException e){
            return true;
        }
    }

    //jwt will check the token expiration during token parsing
    //if the token has expired , the parseSignedClaims will throw ExpiredJwtException

    private Date extractExpiration(String token){
        return Jwts.parser()
        .verifyWith(getSignInKey())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getExpiration();
    }
    public Long extractUserId(String token){
            return Jwts.parser()
            .verifyWith(getSignInKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("userId",Long.class); //Long.class that it is the expected java data type
    }
    public String extractRole(String token){
            return Jwts.parser()
            .verifyWith(getSignInKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("role",String.class);
    }
    //A java method with return type must either return the required type or throw an exception on every possible execution path!
    public Claims extractClaimsFromExpiredToken(String token){
        try{
                Jwts.parser()
                        .verifyWith(getSignInKey())
                        .build()
                        .parseSignedClaims(token);
                //if token has'nt expired,then we cannot move forward so we intentionally throw exception here.
                throw new IllegalArgumentException("Access Denied!Please try after some time!");

        } catch (ExpiredJwtException e) {
            return e.getClaims();
        }
    }
}







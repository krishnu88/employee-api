
package com.example.employee_api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
//Spring boot provides predefined Http status codes.
//we use meaningful names 
//example=HttpStatus.Ok =>200
//when we say dynamic it doesn't mean that spring will automatically decide what status code to return;we need to define what status code to use when somethig happened
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    
    private HttpStatus statusCode;
    private String status;
    private String message;
    private String tokenType;
    private long expiresIn;
    private String accessToken;
    private String refreshToken;
    private UserInfo user;
    //AllArgsConstructor generate a constructor all 8 fields as arguments
    //but here we are passing 6 fields as args so we need to keep custom logic as it is
    public AuthResponse(HttpStatus statusCode, String status, String message,
                        String accessToken, String refreshToken,
                        UserInfo user) {

        this.statusCode = statusCode;
        this.status = status;
        this.message = message;
        this.tokenType = "Bearer";
        this.expiresIn = 300;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.user = user;
    }
    //This custom object converts the HttpStatus object into value
    //Lombok cannot know what explicitly you want
    public int getStatusCode() {
        return statusCode.value();
    }
    //class nested inside other class!
    @Getter
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String email;
        private String role;
    }
}

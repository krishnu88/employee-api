
package com.example.employee_api.dto;

import org.springframework.http.HttpStatus;
//Spring boot provides predefined Http status codes.
//we use meaningful names 
//example=HttpStatus.Ok =>200
//when we say dynamic it doesn't mean that spring will automatically decide what status code to return;we need to define what status code to use when somethig happened
public class AuthResponse {
    
    private HttpStatus statusCode;
    private String status;
    private String message;
    private String tokenType;
    private long expiresIn;
    private String accessToken;
    private String refreshToken;
    private UserInfo user;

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

    public int getStatusCode() {
        return statusCode.value();
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public UserInfo getUser() {
        return user;
    }
    //class nested inside other class!
    public static class UserInfo {
        private Long id;
        private String email;
        private String role;

        public UserInfo(Long id, String email, String role) {
            this.id = id;
            this.email = email;
            this.role = role;
        }

        public Long getId() {
            return id;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }
    }
}

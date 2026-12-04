package com.example.employee_api.dto;

public class LoginRequest {
    private String email;
    private String password;
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    
}
//first time login uisng ram
// {
//     "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJyYW1AZ21haWwuY29tIiwiaWF0IjoxNzk2MzY0OTI3LCJleHAiOjE3OTYzNjUyMjd9.FicyljDuXqGhXVJfHjldF7YptPeDfEDuquMgFPZRg6g",
//     "refreshToken": "s8YPUVoWwnrfAL9KmeXL6-F09MbNOu0yDXWW8miWS-Q"
// }
//now token expired so we will send refresh token to refresh token
// {
//     "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJyYW1AZ21haWwuY29tIiwidXNlcklkIjoxLCJyb2xlIjoiVVNFUiIsImlhdCI6MTc5NjM2Njc4NSwiZXhwIjoxNzk2MzY3MDg1fQ.TNg18eL0xxbgD5yDzuk8CnJWMeugL9VyBdROtZkeWf0",
//     "refreshToken": "pwRlcBoo_md1u05iEm8iCmwC1cXu73sxeXJYHyYO4Yo"
// }
//now again token expired
// {
//     "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJyYW1AZ21haWwuY29tIiwiaWF0IjoxNzk2MzY2MzA0LCJleHAiOjE3OTYzNjY2MDR9.3qfnT1ccij8zggWP0WL-8IZrHS26P87w5vu7Es-R3sk",
//     "refreshToken": "cXJV5-X212JH77omnv8BwT1FSydcDwmnstw8mTUrTTo"
// }
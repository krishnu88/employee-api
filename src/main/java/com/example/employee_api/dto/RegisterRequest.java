package com.example.employee_api.dto;
//dto allows us to send only required fields to user,thus reducing the risk of exposing all the database fields to table
//security concerns
public class RegisterRequest {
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

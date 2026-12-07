package com.example.employee_api.config;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import java.io.IOException;
import org.springframework.stereotype.Component;

//Spring Security handles unauthorized requests before they reach your controller. So we need to configure an AuthenticationEntryPoint.
//it's responsibilty is to hanle situations where user tries to access a endpoint but is'int authorized to do so!


@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint{
    @Override 
    public void commence(HttpServletRequest request,HttpServletResponse response,AuthenticationException authException) throws  IOException, ServletException {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); //represents unauthorized access 401
                //this tells client that we are sending json data
                response.setContentType("application/json");
                // using \ tells java to treat " as character inside string
                response.getWriter().write(
                     "{\"message\":\"Unauthorized!You dont have access to these!\"}"
                );
        }
}
//Global exception handling gives us one central place to handle exceptions across our controllers

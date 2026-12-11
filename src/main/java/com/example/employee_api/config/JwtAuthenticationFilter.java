//this class intercepts incoming requests,checks whether Jwt was provided,validates it and tells spring security who the authenticated user is!

package com.example.employee_api.config;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import com.example.employee_api.service.CustomUserDetailsService;
import com.example.employee_api.service.JwtService;

import java.io.IOException;
//OncePerRequestFilter is a spring provided class that makes it easier to implement a custom filter that runs once per request dispatch.
//registering a security checkpoint in your application's request-processing pipeline
@Component 
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    //dependency injection using constructor
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    public  JwtAuthenticationFilter(JwtService jwtService,CustomUserDetailsService userDetailsService){
    this.jwtService=jwtService;
    this.userDetailsService = userDetailsService;
    } 
    @Override 
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException{ 
            String authHeader=request.getHeader("Authorization"); //will read value of header and store inside authHeader
            //if auth header is empty or does not start with Bearer then execute if condition inside block
            if(authHeader==null || !authHeader.startsWith("Bearer ")){
                        //i have finished my work; you can continue with other filters in the sequence
                      filterChain.doFilter(request, response);
                      return;
            }
            String token=authHeader.substring(7);
            String username=jwtService.extractUsername(token);
            
            UserDetails userDetails=userDetailsService.loadUserByUsername(username);
            if(jwtService.isTokenValid(token, userDetails)){
                //we haven't authenticated the user yet.We've only verified the token.
                //we will put code inside this if block to tell spring security that this user is authenticated
                //this is an object reprsenting an authentication record
                //three parameters
                //userDetails -> who is the user?
                //null-> we pass credentails here
                //what the user is allowed to do? like role and permissions
                //if the logged_in user has role ROLE_USER,Spring knows they are User  
                UsernamePasswordAuthenticationToken authentication=new  UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            filterChain.doFilter(request, response);


    }
    
}

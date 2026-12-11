
package com.example.employee_api.config;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
@Configuration
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,CustomAuthenticationEntryPoint authenticationEntryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint=authenticationEntryPoint;
    }
    //since this hashing object can be required across multiple classes so we register as bean and let spring manage it on behalf of us using Bean annotation.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    //now we need to define which endpoints are protected that is require authentication and which are public
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
    @Bean 
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        //HttpSecurity is an object through which we configure Spring Security.
        //We use it to define the security behaviour of our application.
        http
            .csrf(csrf->csrf.disable())
            //Don't maintain a login session on the server. Each request must provide its own authentication token.
            .sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            )
            .headers(headers -> headers
            .frameOptions(frame -> frame.sameOrigin())  //this allows h2 console frames to load when served from same origin.
            )
            .authorizeHttpRequests(
                auth->auth
                    // Public endpoints
            .requestMatchers("/api/auth/**", "/h2-console/**").permitAll()

            // Both USER and ADMIN can read employee data
            .requestMatchers(HttpMethod.GET, "/api/employees/**")
            .hasAnyRole("USER", "ADMIN")

            // Only ADMIN can create employees
            .requestMatchers(HttpMethod.POST, "/api/employees/**")
            .hasRole("ADMIN")

            // Only ADMIN can update employees
            .requestMatchers(HttpMethod.PUT, "/api/employees/**")
            .hasRole("ADMIN")

            // Only ADMIN can delete employees
            .requestMatchers(HttpMethod.DELETE, "/api/employees/**")
            .hasRole("ADMIN")

            // Any other endpoint requires authentication
            .anyRequest().authenticated()
            )
            .exceptionHandling(exception ->
            exception.authenticationEntryPoint(authenticationEntryPoint)
            );
        return http.build(); //takes the rules and creates SecurityFilterChain!
    }
    //AuthenticationManager is responsible for authenticating an user
    //AuthenticationConfiguration provides Spring Security's configured AuthenticationManager
    //AuthenticationManager = The component that authenticates users.
    // AuthenticationConfiguration = Provides access to the configured manager.
    //This exposes Spring Security's configured AuthenticationManager as a bean.
    @Bean 
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
        return config.getAuthenticationManager();
    }

}
//we are using PasswordEncoder as reference/return type so our code depends on general contract not on some specfic implementation.
//In future if we want to change the hashing algo,we just need to change the object type given the interface supports its implementation.

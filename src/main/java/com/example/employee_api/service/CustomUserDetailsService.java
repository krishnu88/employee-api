package com.example.employee_api.service;
import org.springframework.stereotype.Service;
import com.example.employee_api.entity.User;
import com.example.employee_api.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
@Service 
public class CustomUserDetailsService implements UserDetailsService{

        //dependency injection using constructor
        private final UserRepository userRepository;
        public CustomUserDetailsService(UserRepository userRepository) {
            this.userRepository = userRepository;
        }

    @Override 
    //in our project our username is email!
    public UserDetails loadUserByUsername(String username){
        //checking whether user exists or not!
       User user= userRepository.findByEmail(username).orElseThrow(()->new UsernameNotFoundException("username does not exists!"));
       //now we need to convert User loaded from Database into UserDetails format that spring security expects.
       //User imported from spring security represents a user in the format Spring Security needs for authentication and authorization.
       //It implements UserDetails interface
       return org.springframework.security.core.userdetails.User
        .withUsername(user.getEmail())
        .password(user.getPassword())
        .roles(user.getRole())
        .build();
        //build method will convert this into UserDetails Object!
        // and .roles method will automatically add ROLE_ prefix before role so no need to addit explicitly
    }
}

//we dont need to change our database just to satisfy Spring Security requirements.
package com.example.employee_api.controller;
import org.springframework.web.bind.annotation.RestController;

import com.example.employee_api.dto.AuthResponse;
import com.example.employee_api.dto.LoginRequest;
import com.example.employee_api.dto.RefreshRequest;
import com.example.employee_api.dto.RegisterRequest;
import com.example.employee_api.repository.UserRepository;
import com.example.employee_api.service.JwtService;
import com.example.employee_api.service.RefreshTokenService;
import com.example.employee_api.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
@RestController 
@RequestMapping("/api/auth")
public class AuthController {
    //dependency injection using constructor
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
private final JwtService jwtService;
    public AuthController(UserRepository userRepository,PasswordEncoder passwordEncoder,AuthenticationManager authenticationManager,JwtService jwtService,RefreshTokenService refreshTokenService){
        this.userRepository=userRepository;
        //passwordEncoder will convert plain string password into hashed format before storing it in Database.
        this.passwordEncoder=passwordEncoder;
        this.authenticationManager=authenticationManager;
        this.jwtService=jwtService;
        this.refreshTokenService=refreshTokenService;
    }
    //Spring will recieve the json data due to @RequestBody annotation and convert the json into object using jackson
    //spring will map the json fields to the varible names in class to create object
    //ResponseEntity is the Spring class that helps us manage http responses including the http response code and the data send back to client
   @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest registerRequest) {

    if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("Email is already registered");
    }
    User user=new User();
    user.setEmail(registerRequest.getEmail());
    user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
    user.setRole("USER");    
    userRepository.save(user);

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body("User registered successfully!");
}
//? allows response to contain different type of objects
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest){
        //Creates an authentication request containing the credentials entered by the user.
        //Sends those credentials to Spring Security for verification. if it fails the spring security throws an error!
        //We are not manually comparing passwords here. Spring Security handles that process.
       try{
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));}
        catch(BadCredentialsException ex){
            return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body("Invalid email or password");
        }
        //we only reach this line if authentication succeeds.Otherwise spring security throws an error
        String email=loginRequest.getEmail();
        //we need this method because our refreshtokenservice needs the user so we find it using the below method
        User user=userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("OOPS!User not found!"));
        String accessToken=jwtService.generateToken(user);
        System.out.println("User ID: " + jwtService.extractUserId(accessToken));

        System.out.println("User Role: " + jwtService.extractRole(accessToken));
        String refreshToken=refreshTokenService.createRefreshToken(user);
        //AuthResponse.UserInfo identifies the nested class ;userInfo is the reference variable holding that object!
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
            user.getId(),
            user.getEmail(),
            user.getRole()
        );
        HttpStatus statusCode = HttpStatus.OK;

        AuthResponse response = new AuthResponse(
            statusCode, "SUCCESS", "Login successful",
            accessToken, refreshToken, userInfo
        );
        //.status(statusCode) tells spring that send our http response code to client
        //.body(response) tells spring to send AuthResponse object response back to client in the body of http response
        return ResponseEntity.status(statusCode).body(response);
    }
    //this endpoint is used to map requests for resfresh token
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshRequest refreshRequest){
            AuthResponse authResponse=refreshTokenService.refreshAccessToken(
                    refreshRequest.getAccessToken(),
                    refreshRequest.getRefreshToken()
            );
            //getRefreshToken will give both refreshToken and accessToken so authResponse will contain both of them
            return ResponseEntity.ok(authResponse);
        }
}

//Spring Boot uses Jackson (its JSON serialization library) to convert your Java object into JSON automatically when returning it from a REST controller.
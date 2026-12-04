package com.example.employee_api.exception;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
//used to handle HTTP responses
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.springframework.http.HttpStatus;
//this annotation tells spring that this class will handle exceptions globally across my REST controllers.
@RestControllerAdvice 
public class GlobalExceptionHandler {
    //this annotation tells spring that whenever any unhandled RuntimeException occurs in a controller request,use this method to handle it.
   @ExceptionHandler(InvalidRefreshTokenException.class)
   public ResponseEntity<Map<String,String>> handleInavlidRefreshToken(InvalidRefreshTokenException ex){
            return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message",ex.getMessage()));
   }
}
//don't handle every RuntimeException as a 401 error.
//Your application might throw a RuntimeException because of an unexpected programming bug. That should not be reported as an invalid refresh token.
//Global exception handling gives us one central place to handle exceptions across our controllers

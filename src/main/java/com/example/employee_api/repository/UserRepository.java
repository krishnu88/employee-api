package com.example.employee_api.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.employee_api.entity.User;
import java.util.Optional;
//repository classes are automatically registered as bean by spring
@Repository 
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);   
}

//Optional ->generic that specifies the type of data a class or interface works with.
//findByEmail -> It is custom method that whose sql implementation is provided by Spring data JPA.
//Optional<User> -> represents that user may or may not exist
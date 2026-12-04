package com.example.employee_api.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.employee_api.entity.RefreshToken;

@Repository 
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long>{
    
    //we need to find the user refreshtoken details so we need custom method
    //jpa will understand the method and automatically generate the sql
    Optional<RefreshToken> findByTokenHash(String tokenHash);

}

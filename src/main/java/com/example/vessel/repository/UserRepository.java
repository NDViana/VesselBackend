package com.example.vessel.repository;

import com.example.vessel.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long>{

    // For Account Lookup
    // Optional Avoids null and returns empty
    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);



}

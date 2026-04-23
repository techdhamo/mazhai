package com.mazhai.meaf.repository;

import com.mazhai.meaf.entity.UserMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserMaster, UUID> {
    Optional<UserMaster> findByEmail(String email);
}

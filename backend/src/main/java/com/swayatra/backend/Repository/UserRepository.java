package com.swayatra.backend.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swayatra.backend.Model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // This allows us to find users by email for login later
    User findByEmail(String email);
}
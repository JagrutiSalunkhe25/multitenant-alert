package com.alertsystem.multitenant_alert.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alertsystem.multitenant_alert.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);
}

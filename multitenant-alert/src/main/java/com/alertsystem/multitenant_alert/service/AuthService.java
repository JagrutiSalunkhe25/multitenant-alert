package com.alertsystem.multitenant_alert.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.alertsystem.multitenant_alert.dto.LoginRequest;
import com.alertsystem.multitenant_alert.dto.RegisterRequest;
import com.alertsystem.multitenant_alert.entity.User;
import com.alertsystem.multitenant_alert.repository.TenantRepository;
import com.alertsystem.multitenant_alert.repository.UserRepository;
import com.alertsystem.multitenant_alert.security.JwtUtil;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final TenantRepository tenantRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	public AuthService(UserRepository userRepository,
		TenantRepository tenantRepository,
		PasswordEncoder passwordEncoder,
		JwtUtil jwtUtil) {
		this.userRepository = userRepository;
		this.tenantRepository = tenantRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
	}

// 	public void register(RegisterRequest request) {
// 		if (userRepository.findByEmail(request.getEmail()).isPresent()) {
// 			throw new IllegalArgumentException("Email already in use");
// 		}

// 		var tenant = tenantRepository.findById(request.getTenantId())
// 			.orElseThrow(() -> new IllegalArgumentException("Tenant not found"));

// 		var user = new User();
// 		user.setName(request.getName());
// 		user.setEmail(request.getEmail());
// 		user.setPassword(passwordEncoder.encode(request.getPassword()));
// 		user.setRole(request.getRole());
// 		user.setTenant(tenant);
           
// 		System.out.println("Register called");
// System.out.println("Email: " + request.getEmail());
// System.out.println("TenantId: " + request.getTenantId());
// System.out.println("Role: " + request.getRole());

// 		userRepository.save(user);
// 	}

public void register(RegisterRequest request) {

    System.out.println("========== REGISTER START ==========");
    System.out.println("Email: " + request.getEmail());
    System.out.println("TenantId: " + request.getTenantId());
    System.out.println("Role: " + request.getRole());

    boolean emailExists = userRepository.findByEmail(request.getEmail()).isPresent();
    System.out.println("Email exists? " + emailExists);

    boolean tenantExists = tenantRepository.findById(request.getTenantId()).isPresent();
    System.out.println("Tenant exists? " + tenantExists);

    if (emailExists) {
        throw new IllegalArgumentException("Email already in use");
    }

    var tenant = tenantRepository.findById(request.getTenantId())
            .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));

    var user = new User();
    user.setName(request.getName());
    user.setEmail(request.getEmail());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setRole(request.getRole());
    user.setTenant(tenant);

    userRepository.save(user);

    System.out.println("User saved successfully!");
    System.out.println("========== REGISTER END ==========");
}



	public String login(LoginRequest request) {
		var user = userRepository.findByEmail(request.getEmail())
			.orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new IllegalArgumentException("Invalid credentials");
		}

		return jwtUtil.generateToken(
			user.getEmail(),
			user.getRole().name(),
			user.getTenant().getId()
		);
	}
}

package com.alertsystem.multitenant_alert.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final Key secretKey;

	public JwtUtil(@Value("${security.jwt.secret}") String secret) {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public String generateToken(String email, String role, Long tenantId) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("role", role);
		claims.put("tenantId", tenantId);

		return Jwts.builder()
			.setSubject(email)
			.addClaims(claims)
			.setIssuedAt(new Date())
			.signWith(secretKey, SignatureAlgorithm.HS256)
			.compact();
	}

	public Claims extractClaims(String token) {
		return Jwts.parserBuilder()
			.setSigningKey(secretKey)
			.build()
			.parseClaimsJws(token)
			.getBody();
	}
}

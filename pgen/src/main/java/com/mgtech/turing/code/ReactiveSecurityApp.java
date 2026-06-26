package com.mgtech.turing.code;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.util.Date;

public class ReactiveSecurityApp {

    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS512); // Secure secret key
    private static final long EXPIRATION_TIME = 864_000_000; // 10 days in milliseconds

    public static void main(String[] args) {
        String username = "reactiveUser"; // Simulated username
        String password = "reactivePassword"; // Simulated password

        authenticate(username, password)
            .flatMap(token -> authorize(token))
            .subscribe(
                result -> System.out.println("Authorization success: " + result),
                error -> System.err.println("Error: " + error.getMessage())
            );
    }

    // Asynchronous authentication that generates a JWT token
    private static Mono<String> authenticate(String username, String password) {
        if ("reactiveUser".equals(username) && "reactivePassword".equals(password)) {
            String token = Jwts.builder()
                .setSubject(username)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
            return Mono.just(token); // Return the token as a reactive Mono
        } else {
            return Mono.error(new RuntimeException("Invalid credentials"));
        }
    }

    // Asynchronous authorization that validates the JWT token
    private static Mono<Boolean> authorize(String token) {
        try {
            String user = Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
            // Simulate authorization logic (e.g., checking user roles or permissions)
            boolean hasAccess = true; // Replace with actual authorization logic
            return Mono.just(hasAccess); // Return access status as a reactive Mono
        } catch (Exception e) {
            return Mono.error(new RuntimeException("Authorization failed: " + e.getMessage()));
        }
    }
}
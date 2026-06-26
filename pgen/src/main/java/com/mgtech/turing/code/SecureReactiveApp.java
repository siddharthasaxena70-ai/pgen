package com.mgtech.turing.code;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class SecureReactiveApp {

    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256); // Secret key for JWT
    private static final long EXPIRATION_TIME = 864_000_000; // 10 days

    public static void main(String[] args) {
        String username = "secureUser";
        String password = "securePassword";

        authenticate(username, password)
                .flatMap(token -> authorize(token))
                .subscribe(
                        authorizationResult -> System.out.println("Authorization successful: " + authorizationResult),
                        error -> System.err.println("Error: " + error.getMessage())
                );
    }

    // Authenticate the user and return a JWT
    private static Mono<String> authenticate(String username, String password) {
        if (isValidCredentials(username, password)) { // Validate credentials
            String token = Jwts.builder()
                    .setSubject(username)
                    .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                    .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                    .compact();
            return Mono.just(token);
        } else {
            return Mono.error(new RuntimeException("Invalid credentials"));
        }
    }

    // Validate user credentials (simple example)
    private static boolean isValidCredentials(String username, String password) {
        return "secureUser".equals(username) && "securePassword".equals(password); // Dummy validation
    }

    // Authorize based on the JWT token
    private static Mono<Boolean> authorize(String token) {
        try {
            String user = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
            // Check user roles/permissions here (not implemented for simplicity)
            return Mono.just(true); // Assume user is authorized
        } catch (Exception e) {
            return Mono.error(new RuntimeException("Authorization failed: " + e.getMessage()));
        }
    }
}
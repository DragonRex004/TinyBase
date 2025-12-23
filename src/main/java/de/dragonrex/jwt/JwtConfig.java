package de.dragonrex.jwt;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

public final class JwtConfig {
    private static final String SECRET = "Q9xH7sKpL2ZrFvM4aWnJ8CDeY0T6U1qB5XcSgRVAoIEmyNtj+u3hO";

    public static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes());

    public static final long EXPIRATION_TIME_MS = 1000L * 60 * 60 * 24; // 24 hours

    private JwtConfig() {}
}

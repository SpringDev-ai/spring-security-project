package com.example.user_app.util;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Utility class for handling JSON Web Tokens (JWT).
 * Responsible for generating, validating, and extracting information from JWTs.
 */
@Component
public class JwtUtils {

	@Value("${jwt.secret}")
	private String SECRET_KEY;
	
	@Value("${jwt.expiration}")
	private long EXPIRATION_TIME;
	
	/**
	 * Generates a JWT token for the specified user email and role.
	 *
	 * @param email The user's email (subject).
	 * @param role The user's role.
	 * @return The generated JWT string.
	 */
	public String generateToken(String email, String role) {
		return Jwts.builder()
				.claim("role", role)
				.subject(email)
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
				.signWith(getSigningKey())
				.compact();
	}
	
	/**
	 * Extracts the username (email) from the token.
	 *
	 * @param token The JWT token.
	 * @return The username (email) contained in the token.
	 */
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	/**
	 * Extracts a specific claim from the token.
	 *
	 * @param token The JWT token.
	 * @param claimsResolver A function to extract the desired claim.
	 * @param <T> The type of the claim.
	 * @return The extracted claim.
	 */
	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.verifyWith(getSigningKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	/**
	 * Validates the token against the user details.
	 *
	 * @param token The JWT token.
	 * @param username The username (email) to validate against.
	 * @return True if the token is valid, false otherwise.
	 */
	public boolean validateToken(String token, String username) {
		final String extractedUsername = extractUsername(token);
		return (extractedUsername.equals(username) && !isTokenExpired(token));
	}

	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	private Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}
	
	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
	}

}

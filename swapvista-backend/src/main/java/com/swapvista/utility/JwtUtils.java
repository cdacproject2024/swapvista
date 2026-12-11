package com.swapvista.utility;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

	private static final String CLAIM_TOKEN_TYPE = "type";
	private static final String TYPE_ACCESS = "access";
	private static final String TYPE_REFRESH = "refresh";

	@Value("${com.swapvista.jwt.secret}")
	private String secret;

	@Value("${com.swapvista.jwt.expiration-ms:1800000}")
	private long expirationMs;

	@Value("${com.swapvista.jwt.refresh-expiration-ms:604800000}")
	private long refreshExpirationMs;

	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	public String extractTokenType(String token) {
		return extractClaim(token, claims -> claims.get(CLAIM_TOKEN_TYPE, String.class));
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token).getBody();
	}

	private Boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	public Boolean validateToken(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		final String tokenType = extractTokenType(token);
		boolean isAccess = tokenType == null || TYPE_ACCESS.equals(tokenType);
		return isAccess && username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	public Boolean validateRefreshToken(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		final String tokenType = extractTokenType(token);
		return TYPE_REFRESH.equals(tokenType) && username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	public String generateToken(String userName) {
		Map<String, Object> claims = new HashMap<>();
		claims.put(CLAIM_TOKEN_TYPE, TYPE_ACCESS);
		return createToken(claims, userName, expirationMs);
	}

	public String generateRefreshToken(String userName) {
		Map<String, Object> claims = new HashMap<>();
		claims.put(CLAIM_TOKEN_TYPE, TYPE_REFRESH);
		return createToken(claims, userName, refreshExpirationMs);
	}

	private String createToken(Map<String, Object> claims, String userName, long ttlMs) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
				.setClaims(claims)
				.setSubject(userName)
				.setIssuedAt(new Date(now))
				.setExpiration(new Date(now + ttlMs))
				.signWith(getSignKey(), SignatureAlgorithm.HS256)
				.compact();
	}

	private Key getSignKey() {
		byte[] keyBytes = Decoders.BASE64.decode(secret);
		return Keys.hmacShaKeyFor(keyBytes);
	}
}

package com.course.service;

import io.jsonwebtoken.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
	
	private static final Logger logger = LoggerFactory.getLogger(JwtService.class);

	public static final String TYPE_ACCESS = "access_token";
	public static final String TYPE_REFRESH = "refresh_token";
	public static final String TYPE_VERIFICATION = "email_verification_token";

	@Value("${app.course.jwtExpirationMs}")
	private int ACCESS_TOKEN_TTL;
	
	@Value("${app.course.jwtRefreshExpirationMs}")
	private Long REFRESH_TOKEN_TTL;

	@Value("${app.course.jwtVerificationExpirationMs}")
	private Long VERIFICATION_TOKEN_TTL;

	@Value("${app.course.rsaPrivateKey}")
	private String rsaPrivateKey;
	
	@Value("${app.course.rsaPublicKey}")
	private String rsaPublicKey;

	public String generateAccessToken(String username, String role) {
		Map<String, Object> claims = Map.of(
			"type", TYPE_ACCESS,
			"role", role
		);
		return generateToken(username, claims, ACCESS_TOKEN_TTL);
	}

	public String generateRefreshToken(String username) {
		Map<String, Object> claims = Map.of("type", TYPE_REFRESH);
		return generateToken(username, claims, REFRESH_TOKEN_TTL);
	}

	public String generateVerificationToken(String accountId) {
		Map<String, Object> claims = Map.of("type", TYPE_VERIFICATION);
		return generateToken(accountId, claims, VERIFICATION_TOKEN_TTL);
	}

	private String generateToken(String subject, Map<String, Object> claims, long expirationTtl) {
		long expirationDate = System.currentTimeMillis() + expirationTtl;
		
		return Jwts.builder()
				   .header()
					   .type("JWT")
				   .and()
				   .subject(subject)
				   .claims(claims) 
				   .issuedAt(new Date())
				   .expiration(new Date(expirationDate))
				   .signWith(generatePrivateKey())
				   .compact();
	}

	public String getAccountIdFromVerificationToken(String token) {
		Claims claims = parseAndValidateClaims(token);
		validateTokenType(claims, TYPE_VERIFICATION); 
		return claims.getSubject();
	}
	
	public String getUsernameFromAccessToken(String token) {
		Claims claims = parseAndValidateClaims(token);
		validateTokenType(claims, TYPE_ACCESS);
		return claims.getSubject();
	}

	public String extractRole(String token) {
		return parseAndValidateClaims(token).get("role", String.class);
	}

	public boolean validateToken(String jwtToken) {
		try {
			parseAndValidateClaims(jwtToken);
			return true;
		} catch (Exception e) {
			logger.error("JWT Token validation error: {}", e.getMessage());
			return false;
		}
	}

	private Claims parseAndValidateClaims(String token) {
		return Jwts.parser()
				   .verifyWith(generatePublicKey())
				   .build()
				   .parseSignedClaims(token)
				   .getPayload();
	}


	private void validateTokenType(Claims claims, String expectedType) {
        String tokenType = claims.get("type", String.class);
        if (!expectedType.equals(tokenType)) {
            throw new JwtException("Invalid token type. Expected '" + expectedType + "' but was '" + tokenType + "'");
        }
    }
	
	public String getUsernameFromRefreshToken(String token) {
	    Claims claims = parseAndValidateClaims(token);
	    validateTokenType(claims, TYPE_REFRESH); 
	    return claims.getSubject();
	}
	
	public Date getExpirationDateFromToken(String token) {
	    Claims claims = parseAndValidateClaims(token);
	    return claims.getExpiration();
	}


	public PrivateKey generatePrivateKey() {
		try {
			var keyBytes = Base64.getDecoder().decode(rsaPrivateKey);
			var privateKeySpec = new PKCS8EncodedKeySpec(keyBytes);
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			return keyFactory.generatePrivate(privateKeySpec);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public PublicKey generatePublicKey() {
		try {
			var keyBytes = Base64.getDecoder().decode(rsaPublicKey);
			var publicKeySpec = new X509EncodedKeySpec(keyBytes);
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			return keyFactory.generatePublic(publicKeySpec);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
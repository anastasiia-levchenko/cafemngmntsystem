package com.levchenko.cafemngmtsystem.JWT;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;


@Service
public class JwtService
{
	private final SecretKey secretKey = Jwts.SIG.HS256.key().build();

	public String extractUserNameFromToken(final String token)
	{
		return extractClaims(token, Claims::getSubject);
	}

	public boolean validateToken(final String token, UserDetails userDetails)
	{
		final String username = extractUserNameFromToken(token);
		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	public Date extractExpiration(final String token)
	{
		return extractClaims(token, Claims::getExpiration);
	}

	public <T> T extractClaims(final String token, Function<Claims, T> claimsResolver)
	{
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	public Claims extractAllClaims(final String token)
	{
		return Jwts.parser()
				.verifyWith(secretKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	public String generateToken(final String username, final String role)
	{
		final Map<String, Object> claims = new HashMap<>();
		claims.put("role", role);
		return createToken(claims, username);
	}

	private boolean isTokenExpired(final String token)
	{
		return extractExpiration(token).before(new Date());
	}

	private String createToken(final Map<String, Object> claims, final String subject)
	{
		return Jwts.builder()
				.claims(claims)
				.subject(subject)
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(10)))
				.signWith(secretKey, Jwts.SIG.HS256).compact();
	}

}

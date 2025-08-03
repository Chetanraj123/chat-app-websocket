package com.websocket.jwt;

import javax.crypto.SecretKey;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.websocket.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;
    
    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    public Long extractUserId(String jwtToken) {
        
    	String userIdStr = extractClaim(jwtToken, claims -> String.valueOf(claims.get("userId", Long.class)));
        return userIdStr != null ? Long.parseLong(userIdStr) : null;
    	
    }

    private <T> T extractClaim(String jwtToken, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(jwtToken);
        return claimsResolver.apply(claims);
    }

    public Claims extractAllClaims(String jwtToken) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(jwtToken)
                .getBody();
    }

    public SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    public String generateToken(User user) {
    	return generateToken(new HashMap<>(), user);
    }
    
    public String generateToken(Map<String, Object> extraClaims, User user) {
    	Map<String, Object> claims = new HashMap<>(extraClaims);
    	claims.put("userId", user.getId());
    	
    	return Jwts.builder()
    			.setClaims(claims)
    			.setSubject(user.getUsername())
    			.setIssuedAt(new Date(System.currentTimeMillis()))
    			.setExpiration(new Date(System.currentTimeMillis()+jwtExpiration))
    			.signWith(getSignInKey())
    			.compact();
    }
    
    public boolean isTokenValid(String jwtToken, User user) {
    	
    	final Long userIdFromToken = extractUserId(jwtToken);
    	
    	final Long userId = user.getId();
    	
    	return (userIdFromToken != null && userIdFromToken.equals(userId) && !isTokenExpired(jwtToken));
    }
    
    public boolean isTokenExpired(String jwtToken) {
    	return extractExpiration(jwtToken).before(new Date());
    }
    
    public Date extractExpiration(String jwtToken) {
    	return extractClaim(jwtToken,Claims::getExpiration);
    }
    
}

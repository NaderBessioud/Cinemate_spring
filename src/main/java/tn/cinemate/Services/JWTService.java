package tn.cinemate.Services;

import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import java.security.Key;

@Service
public class JWTService {
	
	 @Value("${jwt.private-key}")
	    private String privateKey;

		
		public String generateToken(UserDetails userdetails) {
			
			  String token=Jwts.builder().setSubject(userdetails.getUsername())
						
						.setIssuedAt(new Date(System.currentTimeMillis()))
						
						.setExpiration(new Date(System.currentTimeMillis()+ 10800000))
						.signWith(getSignKey(), SignatureAlgorithm.HS256)
						.compact();
				return token;
			}
		
		public String generateRefreshToken(Map<String, Object> extractClaims, UserDetails userdetails) {
			return Jwts.builder().setClaims(extractClaims).setSubject(userdetails.getUsername())
					.setIssuedAt(new Date(System.currentTimeMillis()))
					.setExpiration(new Date(System.currentTimeMillis()+ 604800000))
					.signWith(getSignKey(), SignatureAlgorithm.HS256)
					.compact();
		}
		
		private Key getSignKey() {
			byte[] key = Decoders.BASE64.decode(privateKey);
			return Keys.hmacShaKeyFor(key);
		}
		
		public String extractUsername(String token) {
			return extractClaim(token, Claims::getSubject);
		}
		
		private <T> T extractClaim(String token, Function<Claims, T> claimResolvers) {
			final Claims claims = extractAllClaims(token);
			return claimResolvers.apply(claims);
		}
		
		private Claims extractAllClaims(String token) {
			return Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token).getBody();
		}

		public boolean TokenIsValid(String token, UserDetails details) {
			final String useremail = extractUsername(token);
			return (useremail.equals(details.getUsername()) && !isTokenExpired(token));
		}
		
		private boolean isTokenExpired(String token) {
			return extractClaim(token, Claims::getExpiration).before(new Date() );
		}

	}



package br.edu.ads.nexus.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
@Service
public class JwtService {
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration}") private long expiration;
    public String gerarToken(UserDetails userDetails) {
        Map<String,Object> claims = new HashMap<>();
        String authorities = userDetails.getAuthorities().stream()
            .map(a -> a.getAuthority()).collect(Collectors.joining(","));
        claims.put("authorities", authorities);
        return Jwts.builder().setClaims(claims).setSubject(userDetails.getUsername())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getChave(), SignatureAlgorithm.HS256).compact();
    }
    public String extrairEmail(String token) { return extrairClaim(token, Claims::getSubject); }
    public boolean tokenValido(String token, UserDetails ud) {
        return extrairEmail(token).equals(ud.getUsername()) && !tokenExpirado(token);
    }
    private boolean tokenExpirado(String t) { return extrairClaim(t, Claims::getExpiration).before(new Date()); }
    private <T> T extrairClaim(String t, Function<Claims,T> r) {
        return r.apply(Jwts.parserBuilder().setSigningKey(getChave()).build().parseClaimsJws(t).getBody());
    }
    private Key getChave() { return Keys.hmacShaKeyFor(secret.getBytes()); }
}

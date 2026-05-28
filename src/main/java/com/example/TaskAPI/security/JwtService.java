package com.example.TaskAPI.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
    // Hemlighet bör ligga i miljövariabel eller secrets manager i stället för hårdkodning.
    // Skälet är att nyckelrotation och säker drift blir betydligt enklare i produktion.
    private final String secret = "super_hemlig_nyckel_som_ska_vara_lang";
    private final Key key = Keys.hmacShaKeyFor(secret.getBytes());


    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                // Kort livslängd minskar risken om en token skulle läcka.
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 2 ))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String validateTokenAndGetUsername(String token) {
        // Här verifieras signatur och utgångstid i samma steg.
        // Om token är ogiltig kastas undantag, vilket stoppar autentisering för requesten.
        return Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseSignedClaims(token)
                .getBody()
                .getSubject();
    }



}

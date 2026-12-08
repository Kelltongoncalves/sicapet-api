
package br.com.sicapet.api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey chave;
    private final long expiracao;

    public JwtService(
            @Value("${app.jwt.secret}") String segredo,
            @Value("${app.jwt.expiration}") long expiracao) {

        this.chave = Keys.hmacShaKeyFor(
            Decoders.BASE64.decode(segredo)
        );

        this.expiracao = expiracao;
    }

    public String gerarToken(String email) {
        Date agora = new Date();
        Date validade = new Date(agora.getTime() + expiracao);

        return Jwts.builder()
            .subject(email)
            .issuedAt(agora)
            .expiration(validade)
            .signWith(chave)
            .compact();
    }

    public String extrairEmail(String token) {
        return Jwts.parser()
            .verifyWith(chave)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    public long getExpiracao() {
        return expiracao;
    }
}

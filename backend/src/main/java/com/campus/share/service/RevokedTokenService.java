package com.campus.share.service;

import com.campus.share.entity.RevokedToken;
import com.campus.share.repository.RevokedTokenRepository;
import com.campus.share.security.JwtService;
import io.jsonwebtoken.JwtException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RevokedTokenService {

    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public boolean isRevoked(String tokenJti) {
        if (tokenJti == null || tokenJti.isBlank()) {
            return false;
        }
        return revokedTokenRepository.existsByTokenJti(tokenJti);
    }

    @Transactional
    public void revoke(String token, Long userId) {
        try {
            String tokenJti = jwtService.extractJti(token);
            if (tokenJti == null || tokenJti.isBlank() || revokedTokenRepository.existsByTokenJti(tokenJti)) {
                return;
            }

            RevokedToken revokedToken = new RevokedToken();
            revokedToken.setTokenJti(tokenJti);
            revokedToken.setUserId(userId);
            revokedToken.setTokenExpiresAt(LocalDateTime.ofInstant(
                    jwtService.extractExpiration(token).toInstant(),
                    ZoneId.systemDefault()));
            revokedTokenRepository.save(revokedToken);
            cleanupExpired();
        } catch (JwtException ignored) {
            // ignore invalid token during logout for idempotency
        }
    }

    @Transactional
    public void cleanupExpired() {
        revokedTokenRepository.deleteByTokenExpiresAtBefore(LocalDateTime.now().minusMinutes(1));
    }
}

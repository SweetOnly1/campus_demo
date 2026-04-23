package com.campus.share.repository;

import com.campus.share.entity.RevokedToken;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, Long> {

    boolean existsByTokenJti(String tokenJti);

    boolean existsByUserId(Long userId);

    void deleteByUserId(Long userId);

    void deleteByTokenExpiresAtBefore(LocalDateTime time);
}

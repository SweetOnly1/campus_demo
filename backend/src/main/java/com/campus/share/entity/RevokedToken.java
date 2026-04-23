package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RevokedToken {

    private Long revokedTokenId;
    private String tokenJti;
    private Long userId;
    private LocalDateTime tokenExpiresAt;
    private LocalDateTime revokedAt;
}

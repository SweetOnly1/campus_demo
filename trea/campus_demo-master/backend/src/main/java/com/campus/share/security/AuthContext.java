package com.campus.share.security;

import com.campus.share.exception.ApiException;
import java.util.Objects;
import org.springframework.security.core.Authentication;

public final class AuthContext {

    private AuthContext() {
    }

    public static Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new ApiException("Authentication required");
        }
        return details.getUserId();
    }

    public static boolean hasRole(Authentication authentication, String roleName) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> Objects.equals(auth.getAuthority(), "ROLE_" + roleName));
    }
}

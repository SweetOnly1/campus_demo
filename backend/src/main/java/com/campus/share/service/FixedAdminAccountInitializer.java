package com.campus.share.service;

import com.campus.share.config.AdminAccountProperties;
import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import com.campus.share.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class FixedAdminAccountInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminAccountProperties adminAccountProperties;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void ensureFixedAdminAccount() {
        String account = normalize(adminAccountProperties.getAccount());
        String password = normalize(adminAccountProperties.getPassword());
        String fullName = normalize(adminAccountProperties.getFullName());

        if (account == null || password == null) {
            return;
        }

        User admin = userRepository.findByLoginAccount(account)
                .or(() -> userRepository.findByStudentNo(account))
                .orElseGet(User::new);

        admin.setLoginAccount(account);
        admin.setStudentNo(account);
        admin.setPhoneNumber(null);
        admin.setFullName(fullName == null ? "System Admin" : fullName);
        admin.setUserRole(UserRole.ADMIN);
        admin.setEnabled(true);
        admin.setPasswordHash(passwordEncoder.encode(password));

        userRepository.save(admin);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}

package com.campus.share.repository;

import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLoginAccount(String loginAccount);

    Optional<User> findByStudentNo(String studentNo);

    Optional<User> findByPhoneNumber(String phoneNumber);

    @Query("SELECT u FROM User u WHERE u.loginAccount = :account OR u.studentNo = :account OR u.phoneNumber = :account")
    Optional<User> findByStudentNoOrPhoneNumber(@Param("account") String account);

    @Query("""
            SELECT u FROM User u
            WHERE (:keyword IS NULL OR
                LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(COALESCE(u.loginAccount, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(COALESCE(u.phoneNumber, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(COALESCE(u.studentNo, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:role IS NULL OR u.userRole = :role)
              AND (:enabled IS NULL OR u.enabled = :enabled)
            ORDER BY u.registeredAt DESC
            """)
    Page<User> searchForAdmin(
            @Param("keyword") String keyword,
            @Param("role") UserRole role,
            @Param("enabled") Boolean enabled,
            Pageable pageable
    );

    boolean existsByStudentNo(String studentNo);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByLoginAccount(String loginAccount);

        List<User> findByUserRoleAndEnabledTrue(UserRole userRole);
}

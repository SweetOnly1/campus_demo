package com.campus.share.mapper;

import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    User findById(@Param("userId") Long userId);

    User findByLoginAccount(@Param("loginAccount") String loginAccount);

    User findByStudentNo(@Param("studentNo") String studentNo);

    User findByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    User findByStudentNoOrPhoneNumber(@Param("account") String account);

    List<User> searchForAdmin(@Param("keyword") String keyword,
                              @Param("role") UserRole role,
                              @Param("enabled") Boolean enabled,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    long searchForAdminCount(@Param("keyword") String keyword,
                             @Param("role") UserRole role,
                             @Param("enabled") Boolean enabled);

    boolean existsByStudentNo(@Param("studentNo") String studentNo);

    boolean existsByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    boolean existsByLoginAccount(@Param("loginAccount") String loginAccount);

    boolean existsById(@Param("userId") Long userId);

    List<User> findByUserRoleAndEnabledTrue(@Param("userRole") UserRole userRole);

    void insert(User user);

    void update(User user);

    void deleteById(@Param("userId") Long userId);
}

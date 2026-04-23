package com.campus.share.repository;

import com.campus.share.entity.Activity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    @Query("""
            SELECT a FROM Activity a
            WHERE (:teacherId IS NULL OR a.teacher.userId = :teacherId)
              AND (:keyword IS NULL OR
                    LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(a.activityDescription) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:startDate IS NULL OR a.startDate >= :startDate)
              AND (:endDate IS NULL OR a.endDate <= :endDate)
            ORDER BY a.createdAt DESC
            """)
    Page<Activity> searchForAdmin(
            @Param("teacherId") Long teacherId,
            @Param("keyword") String keyword,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    @Query("""
            SELECT a FROM Activity a
            WHERE (:keyword IS NULL OR
                  LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                  LOWER(a.activityDescription) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY a.startDate ASC, a.createdAt DESC
            """)
    Page<Activity> searchForHomepage(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
            SELECT a FROM Activity a
            WHERE a.endDate >= :today
            ORDER BY a.startDate ASC, a.createdAt DESC
            """)
    List<Activity> findTopForHomepage(@Param("today") LocalDate today, Pageable pageable);

    List<Activity> findByTeacherUserIdOrderByCreatedAtDesc(Long teacherId);

        List<Activity> findByItemsItemId(Long itemId);

        boolean existsByItemsItemId(Long itemId);

    boolean existsByTeacherUserId(Long teacherId);
}

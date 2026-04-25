package com.campus.share.mapper;

import com.campus.share.entity.Activity;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ActivityMapper {

    Activity findById(@Param("activityId") Long activityId);

    List<Activity> searchForAdmin(@Param("teacherId") Long teacherId,
                                  @Param("keyword") String keyword,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    long searchForAdminCount(@Param("teacherId") Long teacherId,
                             @Param("keyword") String keyword,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate);

    List<Activity> searchForHomepage(@Param("keyword") String keyword,
                                     @Param("offset") int offset,
                                     @Param("limit") int limit);

    long searchForHomepageCount(@Param("keyword") String keyword);

    List<Activity> findTopForHomepage(@Param("today") LocalDate today,
                                      @Param("limit") int limit);

    List<Activity> findByTeacherUserIdOrderByCreatedAtDesc(@Param("teacherId") Long teacherId);

    List<Activity> findByItemsItemId(@Param("itemId") Long itemId);

    boolean existsByItemsItemId(@Param("itemId") Long itemId);

    boolean existsByTeacherUserId(@Param("teacherUserId") Long teacherUserId);

    void insert(Activity activity);

    void update(Activity activity);

    void deleteById(@Param("activityId") Long activityId);

    void insertActivityItem(@Param("activityId") Long activityId, @Param("itemId") Long itemId);

    void deleteActivityItemByActivityId(@Param("activityId") Long activityId);

    void deleteActivityItemByItemId(@Param("itemId") Long itemId);

    List<Long> findItemIdsByActivityId(@Param("activityId") Long activityId);
}

package com.campus.share.mapper;

import com.campus.share.entity.ActivityDonation;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ActivityDonationMapper {

    List<ActivityDonation> findByActivityActivityIdOrderBySubmittedAtDesc(@Param("activityId") Long activityId);

    List<ActivityDonation> findByActivityActivityIdAndStudentUserIdOrderBySubmittedAtDesc(@Param("activityId") Long activityId,
                                                                                          @Param("studentUserId") Long studentUserId);

    ActivityDonation findByDonationIdAndActivityActivityId(@Param("donationId") Long donationId,
                                                           @Param("activityId") Long activityId);

    long countByActivityActivityId(@Param("activityId") Long activityId);

    void deleteByStudentUserId(@Param("studentUserId") Long studentUserId);

    void insert(ActivityDonation donation);

    void update(ActivityDonation donation);

    void deleteById(@Param("donationId") Long donationId);

    int bulkAcceptByActivityId(@Param("activityId") Long activityId);
}

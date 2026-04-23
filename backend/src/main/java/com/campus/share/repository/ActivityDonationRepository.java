package com.campus.share.repository;

import com.campus.share.entity.ActivityDonation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityDonationRepository extends JpaRepository<ActivityDonation, Long> {

    List<ActivityDonation> findByActivityActivityIdOrderBySubmittedAtDesc(Long activityId);

    List<ActivityDonation> findByActivityActivityIdAndStudentUserIdOrderBySubmittedAtDesc(Long activityId, Long studentUserId);

    Optional<ActivityDonation> findByDonationIdAndActivityActivityId(Long donationId, Long activityId);

    long countByActivityActivityId(Long activityId);

    void deleteByStudentUserId(Long studentUserId);
}

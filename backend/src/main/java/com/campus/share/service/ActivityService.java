package com.campus.share.service;

import com.campus.share.dto.ActivityCreateRequest;
import com.campus.share.dto.ActivityDonationCreateRequest;
import com.campus.share.dto.ActivityDonationResponse;
import com.campus.share.dto.ActivityResponse;
import com.campus.share.dto.ActivityUpsertRequest;
import com.campus.share.dto.PageResponse;
import com.campus.share.entity.Activity;
import com.campus.share.entity.ActivityDonation;
import com.campus.share.entity.ActivityDonationStatus;
import com.campus.share.entity.Item;
import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import com.campus.share.exception.ApiException;
import com.campus.share.repository.ActivityDonationRepository;
import com.campus.share.repository.ActivityRepository;
import com.campus.share.repository.ItemRepository;
import com.campus.share.repository.UserRepository;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivityDonationRepository activityDonationRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public PageResponse<ActivityResponse> searchForHomepage(String keyword, int page, int size) {
        Page<Activity> activityPage = activityRepository.searchForHomepage(
                normalize(keyword),
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50))
        );
        List<ActivityResponse> content = activityPage.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(content, activityPage.getNumber(), activityPage.getSize(),
                activityPage.getTotalElements(), activityPage.getTotalPages());
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> listTopActivities(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 12);
        LocalDate today = LocalDate.now();
        return activityRepository.findTopForHomepage(today, PageRequest.of(0, safeLimit)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ActivityResponse getActivityDetail(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ApiException("Activity not found"));
        return toResponse(activity);
    }

    @Transactional(readOnly = true)
    public PageResponse<ActivityResponse> searchForAdmin(
            Long teacherId, String keyword, LocalDate startDate, LocalDate endDate, int page, int size) {
        Page<Activity> activityPage = activityRepository.searchForAdmin(
                teacherId,
                normalize(keyword),
                startDate,
                endDate,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50))
        );
        List<ActivityResponse> content = activityPage.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(content, activityPage.getNumber(), activityPage.getSize(),
                activityPage.getTotalElements(), activityPage.getTotalPages());
    }

    @Transactional
    public ActivityResponse create(ActivityUpsertRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());
        User teacher = getTeacher(request.getTeacherId());

        Activity activity = new Activity();
        applyChanges(activity, request, teacher);
        return toResponse(activityRepository.save(activity));
    }

    @Transactional
    public ActivityResponse createByTeacher(Long teacherUserId, ActivityCreateRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());
        User teacher = getTeacher(teacherUserId);

        Activity activity = new Activity();
        activity.setTitle(request.getTitle().trim());
        activity.setActivityDescription(request.getActivityDescription().trim());
        activity.setStartDate(request.getStartDate());
        activity.setEndDate(request.getEndDate());
        activity.setTeacher(teacher);
        activity.setItems(new HashSet<>());

        return toResponse(activityRepository.save(activity));
    }

    @Transactional
    public ActivityResponse update(Long activityId, ActivityUpsertRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ApiException("Activity not found"));
        User teacher = getTeacher(request.getTeacherId());
        applyChanges(activity, request, teacher);
        return toResponse(activityRepository.save(activity));
    }

    @Transactional
    public void delete(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ApiException("Activity not found"));
        activityRepository.delete(activity);
    }

        @Transactional(readOnly = true)
        public List<ActivityResponse> listTeacherActivities(Long teacherUserId) {
        User teacher = getTeacher(teacherUserId);
        return activityRepository.findByTeacherUserIdOrderByCreatedAtDesc(teacher.getUserId()).stream()
            .map(this::toResponse)
            .toList();
        }

        @Transactional
        public ActivityDonationResponse submitDonation(
            Long activityId,
            Long studentUserId,
            ActivityDonationCreateRequest request) {
        Activity activity = activityRepository.findById(activityId)
            .orElseThrow(() -> new ApiException("Activity not found"));

        User student = userRepository.findById(studentUserId)
            .orElseThrow(() -> new ApiException("User not found"));
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new ApiException("Only students can submit activity donations");
        }

        ActivityDonation donation = new ActivityDonation();
        donation.setActivity(activity);
        donation.setStudent(student);
        donation.setDonationItemName(request.getDonationItemName().trim());
        donation.setDonationDescription(request.getDonationDescription().trim());
        donation.setContactInfo(normalize(request.getContactInfo()));
        donation.setDonationStatus(ActivityDonationStatus.SUBMITTED);

        return toDonationResponse(activityDonationRepository.save(donation));
        }

    @Transactional(readOnly = true)
    public List<ActivityDonationResponse> listDonationsForTeacher(Long activityId, Long teacherUserId) {
        Activity activity = activityRepository.findById(activityId)
            .orElseThrow(() -> new ApiException("Activity not found"));
        if (!activity.getTeacher().getUserId().equals(teacherUserId)) {
            throw new ApiException("Only the activity teacher can view donation details");
        }
        return activityDonationRepository.findByActivityActivityIdOrderBySubmittedAtDesc(activityId).stream()
            .map(this::toDonationResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityDonationResponse> listDonationsForStudent(Long activityId, Long studentUserId) {
        activityRepository.findById(activityId).orElseThrow(() -> new ApiException("活动不存在"));
        User student = userRepository.findById(studentUserId)
                .orElseThrow(() -> new ApiException("用户不存在"));
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new ApiException("仅学生可以查看自己的活动捐赠记录");
        }

        return activityDonationRepository
                .findByActivityActivityIdAndStudentUserIdOrderBySubmittedAtDesc(activityId, studentUserId)
                .stream()
                .map(this::toDonationResponse)
                .toList();
    }

    @Transactional
    public ActivityDonationResponse updateDonationStatus(
            Long activityId,
            Long donationId,
            Long teacherUserId,
            ActivityDonationStatus status) {
        Activity activity = activityRepository.findById(activityId)
            .orElseThrow(() -> new ApiException("Activity not found"));
        if (!activity.getTeacher().getUserId().equals(teacherUserId)) {
            throw new ApiException("Only the activity teacher can update donation status");
        }

        ActivityDonation donation = activityDonationRepository.findByDonationIdAndActivityActivityId(donationId, activityId)
            .orElseThrow(() -> new ApiException("Activity donation not found"));
        donation.setDonationStatus(status);
        return toDonationResponse(activityDonationRepository.save(donation));
    }

    @Transactional
    public void deleteDonation(Long activityId, Long donationId, Long operatorUserId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ApiException("活动不存在"));
        ActivityDonation donation = activityDonationRepository.findByDonationIdAndActivityActivityId(donationId, activityId)
                .orElseThrow(() -> new ApiException("捐赠记录不存在"));

        boolean isActivityTeacher = activity.getTeacher().getUserId().equals(operatorUserId);
        if (isActivityTeacher) {
            activityDonationRepository.delete(donation);
            return;
        }

        boolean isDonationOwner = donation.getStudent().getUserId().equals(operatorUserId);
        if (!isDonationOwner) {
            throw new ApiException("无权删除该捐赠记录");
        }
        if (donation.getDonationStatus() != ActivityDonationStatus.SUBMITTED) {
            throw new ApiException("该捐赠记录已被老师处理，不能删除");
        }

        activityDonationRepository.delete(donation);
    }

    private void applyChanges(Activity activity, ActivityUpsertRequest request, User teacher) {
        activity.setTitle(request.getTitle().trim());
        activity.setActivityDescription(request.getActivityDescription().trim());
        activity.setStartDate(request.getStartDate());
        activity.setEndDate(request.getEndDate());
        activity.setTeacher(teacher);
        activity.setItems(resolveItems(request.getItemIds()));
    }

    private Set<Item> resolveItems(List<Long> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Item> items = itemRepository.findAllById(itemIds);
        if (items.size() != itemIds.size()) {
            throw new ApiException("Some activity items do not exist");
        }
        return new HashSet<>(items);
    }

    private User getTeacher(Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ApiException("Teacher not found"));
        if (teacher.getUserRole() != UserRole.TEACHER) {
            throw new ApiException("Assigned user is not a teacher");
        }
        return teacher;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new ApiException("End date must be on or after start date");
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private ActivityResponse toResponse(Activity activity) {
        List<Long> itemIds = activity.getItems().stream()
                .map(Item::getItemId)
                .sorted()
                .toList();
        long donationCount = activityDonationRepository.countByActivityActivityId(activity.getActivityId());
        return ActivityResponse.builder()
                .activityId(activity.getActivityId())
                .title(activity.getTitle())
                .activityDescription(activity.getActivityDescription())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .teacherId(activity.getTeacher().getUserId())
                .teacherName(activity.getTeacher().getFullName())
                .itemIds(itemIds)
            .donationCount(donationCount)
                .createdAt(activity.getCreatedAt())
                .updatedAt(activity.getUpdatedAt())
                .build();
    }

    private ActivityDonationResponse toDonationResponse(ActivityDonation donation) {
        return ActivityDonationResponse.builder()
            .donationId(donation.getDonationId())
            .activityId(donation.getActivity().getActivityId())
            .studentUserId(donation.getStudent().getUserId())
            .studentName(donation.getStudent().getFullName())
            .donationItemName(donation.getDonationItemName())
            .donationDescription(donation.getDonationDescription())
            .contactInfo(donation.getContactInfo())
            .donationStatus(donation.getDonationStatus())
            .submittedAt(donation.getSubmittedAt())
            .updatedAt(donation.getUpdatedAt())
            .build();
    }
}

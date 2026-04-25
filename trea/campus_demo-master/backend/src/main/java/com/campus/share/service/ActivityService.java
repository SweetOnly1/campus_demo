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
import com.campus.share.mapper.ActivityDonationMapper;
import com.campus.share.mapper.ActivityMapper;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.UserMapper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityMapper activityMapper;
    private final ActivityDonationMapper activityDonationMapper;
    private final UserMapper userMapper;
    private final ItemMapper itemMapper;

    @Transactional(readOnly = true)
    public PageResponse<ActivityResponse> searchForHomepage(String keyword, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = Math.max(page, 0) * safeSize;

        long totalElements = activityMapper.searchForHomepageCount(normalize(keyword));
        List<Activity> activities = activityMapper.searchForHomepage(normalize(keyword), offset, safeSize);

        List<ActivityResponse> content = activities.stream().map(this::toResponse).toList();
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(content, Math.max(page, 0), safeSize, totalElements, totalPages);
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> listTopActivities(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 12);
        LocalDate today = LocalDate.now();
        return activityMapper.findTopForHomepage(today, safeLimit).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ActivityResponse getActivityDetail(Long activityId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("Activity not found");
        }
        return toResponse(activity);
    }

    @Transactional(readOnly = true)
    public PageResponse<ActivityResponse> searchForAdmin(
            Long teacherId, String keyword, LocalDate startDate, LocalDate endDate, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = Math.max(page, 0) * safeSize;

        long totalElements = activityMapper.searchForAdminCount(teacherId, normalize(keyword), startDate, endDate);
        List<Activity> activities = activityMapper.searchForAdmin(teacherId, normalize(keyword), startDate, endDate, offset, safeSize);

        List<ActivityResponse> content = activities.stream().map(this::toResponse).toList();
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(content, Math.max(page, 0), safeSize, totalElements, totalPages);
    }

    @Transactional
    public ActivityResponse create(ActivityUpsertRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());
        User teacher = getTeacher(request.getTeacherId());

        Activity activity = new Activity();
        applyChanges(activity, request, teacher);
        activityMapper.insert(activity);

        saveActivityItems(activity.getActivityId(), resolveItems(request.getItemIds()));
        return toResponse(activity);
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
        activity.setTeacherId(teacher.getUserId());
        activity.setTeacher(teacher);
        activity.setItems(new HashSet<>());

        activityMapper.insert(activity);
        return toResponse(activity);
    }

    @Transactional
    public ActivityResponse update(Long activityId, ActivityUpsertRequest request) {
        validateDateRange(request.getStartDate(), request.getEndDate());
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("Activity not found");
        }
        User teacher = getTeacher(request.getTeacherId());
        applyChanges(activity, request, teacher);
        activityMapper.update(activity);

        activityMapper.deleteActivityItemByActivityId(activityId);
        saveActivityItems(activityId, resolveItems(request.getItemIds()));
        return toResponse(activity);
    }

    @Transactional
    public void delete(Long activityId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("Activity not found");
        }
        activityMapper.deleteActivityItemByActivityId(activityId);
        activityMapper.deleteById(activityId);
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> listTeacherActivities(Long teacherUserId) {
        User teacher = getTeacher(teacherUserId);
        return activityMapper.findByTeacherUserIdOrderByCreatedAtDesc(teacher.getUserId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ActivityDonationResponse submitDonation(
            Long activityId,
            Long studentUserId,
            ActivityDonationCreateRequest request) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("Activity not found");
        }

        User student = userMapper.findById(studentUserId);
        if (student == null) {
            throw new ApiException("User not found");
        }
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new ApiException("Only students can submit activity donations");
        }

        ActivityDonation donation = new ActivityDonation();
        donation.setActivityId(activityId);
        donation.setActivity(activity);
        donation.setStudentUserId(studentUserId);
        donation.setStudent(student);
        donation.setDonationItemName(request.getDonationItemName().trim());
        donation.setDonationDescription(request.getDonationDescription().trim());
        donation.setContactInfo(normalize(request.getContactInfo()));
        donation.setDonationStatus(ActivityDonationStatus.SUBMITTED);

        activityDonationMapper.insert(donation);
        return toDonationResponse(donation);
    }

    @Transactional(readOnly = true)
    public List<ActivityDonationResponse> listDonationsForTeacher(Long activityId, Long teacherUserId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("Activity not found");
        }
        if (!activity.getTeacher().getUserId().equals(teacherUserId)) {
            throw new ApiException("Only the activity teacher can view donation details");
        }
        return activityDonationMapper.findByActivityActivityIdOrderBySubmittedAtDesc(activityId).stream()
                .map(this::toDonationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityDonationResponse> listDonationsForStudent(Long activityId, Long studentUserId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("活动不存在");
        }
        User student = userMapper.findById(studentUserId);
        if (student == null) {
            throw new ApiException("用户不存在");
        }
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new ApiException("仅学生可以查看自己的活动捐赠记录");
        }

        return activityDonationMapper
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
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("Activity not found");
        }
        if (!activity.getTeacher().getUserId().equals(teacherUserId)) {
            throw new ApiException("Only the activity teacher can update donation status");
        }

        ActivityDonation donation = activityDonationMapper.findByDonationIdAndActivityActivityId(donationId, activityId);
        if (donation == null) {
            throw new ApiException("Activity donation not found");
        }
        donation.setDonationStatus(status);
        activityDonationMapper.update(donation);
        return toDonationResponse(donation);
    }

    @Transactional
    public int bulkAcceptDonations(Long activityId, Long teacherUserId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("Activity not found");
        }
        if (!activity.getTeacher().getUserId().equals(teacherUserId)) {
            throw new ApiException("Only the activity teacher can accept donations");
        }
        return activityDonationMapper.bulkAcceptByActivityId(activityId);
    }

    @Transactional
    public void deleteDonation(Long activityId, Long donationId, Long operatorUserId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new ApiException("活动不存在");
        }
        ActivityDonation donation = activityDonationMapper.findByDonationIdAndActivityActivityId(donationId, activityId);
        if (donation == null) {
            throw new ApiException("捐赠记录不存在");
        }

        boolean isActivityTeacher = activity.getTeacher().getUserId().equals(operatorUserId);
        if (isActivityTeacher) {
            activityDonationMapper.deleteById(donationId);
            return;
        }

        boolean isDonationOwner = donation.getStudent().getUserId().equals(operatorUserId);
        if (!isDonationOwner) {
            throw new ApiException("无权删除该捐赠记录");
        }
        if (donation.getDonationStatus() != ActivityDonationStatus.SUBMITTED) {
            throw new ApiException("该捐赠记录已被老师处理，不能删除");
        }

        activityDonationMapper.deleteById(donationId);
    }

    private void applyChanges(Activity activity, ActivityUpsertRequest request, User teacher) {
        activity.setTitle(request.getTitle().trim());
        activity.setActivityDescription(request.getActivityDescription().trim());
        activity.setStartDate(request.getStartDate());
        activity.setEndDate(request.getEndDate());
        activity.setTeacherId(teacher.getUserId());
        activity.setTeacher(teacher);
        activity.setItems(resolveItems(request.getItemIds()));
    }

    private void saveActivityItems(Long activityId, Set<Item> items) {
        for (Item item : items) {
            activityMapper.insertActivityItem(activityId, item.getItemId());
        }
    }

    private Set<Item> resolveItems(List<Long> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Item> items = itemMapper.findAllById(itemIds);
        if (items.size() != itemIds.size()) {
            throw new ApiException("Some activity items do not exist");
        }
        return new HashSet<>(items);
    }

    private User getTeacher(Long teacherId) {
        User teacher = userMapper.findById(teacherId);
        if (teacher == null) {
            throw new ApiException("Teacher not found");
        }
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
        List<Long> itemIds;
        if (activity.getItems() != null && !activity.getItems().isEmpty()) {
            itemIds = activity.getItems().stream()
                    .map(Item::getItemId)
                    .sorted()
                    .toList();
        } else {
            itemIds = activityMapper.findItemIdsByActivityId(activity.getActivityId()).stream()
                    .sorted()
                    .toList();
        }
        long donationCount = activityDonationMapper.countByActivityActivityId(activity.getActivityId());
        return ActivityResponse.builder()
                .activityId(activity.getActivityId())
                .title(activity.getTitle())
                .activityDescription(activity.getActivityDescription())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .teacherId(activity.getTeacher() != null ? activity.getTeacher().getUserId() : activity.getTeacherId())
                .teacherName(activity.getTeacher() != null ? activity.getTeacher().getFullName() : null)
                .itemIds(itemIds)
                .donationCount(donationCount)
                .createdAt(activity.getCreatedAt())
                .updatedAt(activity.getUpdatedAt())
                .build();
    }

    private ActivityDonationResponse toDonationResponse(ActivityDonation donation) {
        return ActivityDonationResponse.builder()
                .donationId(donation.getDonationId())
                .activityId(donation.getActivity() != null ? donation.getActivity().getActivityId() : donation.getActivityId())
                .studentUserId(donation.getStudent() != null ? donation.getStudent().getUserId() : donation.getStudentUserId())
                .studentName(donation.getStudent() != null ? donation.getStudent().getFullName() : null)
                .donationItemName(donation.getDonationItemName())
                .donationDescription(donation.getDonationDescription())
                .contactInfo(donation.getContactInfo())
                .donationStatus(donation.getDonationStatus())
                .submittedAt(donation.getSubmittedAt())
                .updatedAt(donation.getUpdatedAt())
                .build();
    }
}

package com.campus.share.controller;

import com.campus.share.dto.ActivityCreateRequest;
import com.campus.share.dto.ActivityDonationCreateRequest;
import com.campus.share.dto.ActivityDonationResponse;
import com.campus.share.dto.ActivityDonationStatusUpdateRequest;
import com.campus.share.dto.ActivityResponse;
import com.campus.share.dto.PageResponse;
import com.campus.share.security.AuthContext;
import com.campus.share.service.ActivityService;
import com.campus.share.service.ExportService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final ExportService exportService;

    @GetMapping
    public PageResponse<ActivityResponse> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return activityService.searchForHomepage(keyword, page, size);
    }

    @GetMapping("/top")
    public List<ActivityResponse> listTop(@RequestParam(defaultValue = "5") int limit) {
        return activityService.listTopActivities(limit);
    }

    @GetMapping("/{activityId}")
    public ActivityResponse detail(@PathVariable Long activityId) {
        return activityService.getActivityDetail(activityId);
    }

    @PostMapping("/teacher")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse createByTeacher(@Valid @RequestBody ActivityCreateRequest request, Authentication authentication) {
        return activityService.createByTeacher(AuthContext.currentUserId(authentication), request);
    }

    @GetMapping("/teacher/mine")
    public List<ActivityResponse> myTeacherActivities(Authentication authentication) {
        return activityService.listTeacherActivities(AuthContext.currentUserId(authentication));
    }

    @PostMapping("/{activityId}/donations")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityDonationResponse submitDonation(
            @PathVariable Long activityId,
            @Valid @RequestBody ActivityDonationCreateRequest request,
            Authentication authentication) {
        return activityService.submitDonation(activityId, AuthContext.currentUserId(authentication), request);
    }

    @GetMapping("/{activityId}/donations")
    public List<ActivityDonationResponse> listDonations(@PathVariable Long activityId, Authentication authentication) {
        return activityService.listDonationsForTeacher(activityId, AuthContext.currentUserId(authentication));
    }

    @GetMapping("/{activityId}/donations/mine")
    public List<ActivityDonationResponse> listMyDonations(@PathVariable Long activityId, Authentication authentication) {
        return activityService.listDonationsForStudent(activityId, AuthContext.currentUserId(authentication));
    }

    @PutMapping("/{activityId}/donations/{donationId}/status")
    public ActivityDonationResponse updateDonationStatus(
            @PathVariable Long activityId,
            @PathVariable Long donationId,
            @Valid @RequestBody ActivityDonationStatusUpdateRequest request,
            Authentication authentication) {
        return activityService.updateDonationStatus(activityId, donationId, AuthContext.currentUserId(authentication), request.getStatus());
    }

    @DeleteMapping("/{activityId}/donations/{donationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDonation(
            @PathVariable Long activityId,
            @PathVariable Long donationId,
            Authentication authentication) {
        activityService.deleteDonation(activityId, donationId, AuthContext.currentUserId(authentication));
    }

    @PutMapping("/{activityId}/donations/bulk-accept")
    public Map<String, Object> bulkAcceptDonations(@PathVariable Long activityId, Authentication authentication) {
        int count = activityService.bulkAcceptDonations(activityId, AuthContext.currentUserId(authentication));
        return Map.of("acceptedCount", count);
    }

    @GetMapping("/{activityId}/donations/export")
    public ResponseEntity<byte[]> exportDonations(@PathVariable Long activityId, Authentication authentication) throws IOException {
        activityService.listDonationsForTeacher(activityId, AuthContext.currentUserId(authentication));
        byte[] data = exportService.exportActivityDonations(activityId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "activity-" + activityId + "-donations.xlsx");
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}

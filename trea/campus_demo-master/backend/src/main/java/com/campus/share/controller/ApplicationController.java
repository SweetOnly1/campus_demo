package com.campus.share.controller;

import com.campus.share.dto.ApplicationCreateRequest;
import com.campus.share.dto.ClaimResponse;
import com.campus.share.security.AuthContext;
import com.campus.share.service.ClaimService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ClaimService claimService;

    @PostMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse apply(
            @PathVariable Long itemId,
            @Valid @RequestBody ApplicationCreateRequest request,
            Authentication authentication) {
        return claimService.createByRequester(itemId, AuthContext.currentUserId(authentication), request.getRequestNote());
    }

    @GetMapping("/mine")
    public List<ClaimResponse> myApplications(Authentication authentication) {
        return claimService.listMyClaims(AuthContext.currentUserId(authentication));
    }

    @GetMapping("/inbox")
    public List<ClaimResponse> applicationsToReview(Authentication authentication) {
        return claimService.listInbox(AuthContext.currentUserId(authentication));
    }

    @GetMapping("/items/{itemId}")
    public List<ClaimResponse> itemApplications(@PathVariable Long itemId, Authentication authentication) {
        Long userId = AuthContext.currentUserId(authentication);
        boolean isAdmin = AuthContext.hasRole(authentication, "ADMIN");
        return claimService.listItemApplications(itemId, userId, isAdmin);
    }

    @PutMapping("/{applicationId}/approve")
    public ClaimResponse approve(@PathVariable("applicationId") Long applicationId, Authentication authentication) {
        return claimService.approve(applicationId, AuthContext.currentUserId(authentication));
    }

    @PutMapping("/{applicationId}/reject")
    public ClaimResponse reject(@PathVariable("applicationId") Long applicationId, Authentication authentication) {
        return claimService.reject(applicationId, AuthContext.currentUserId(authentication));
    }

    @PutMapping("/{applicationId}/cancel")
    public ClaimResponse cancel(@PathVariable("applicationId") Long applicationId, Authentication authentication) {
        return claimService.cancel(applicationId, AuthContext.currentUserId(authentication));
    }
}

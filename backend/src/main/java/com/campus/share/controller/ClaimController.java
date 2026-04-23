package com.campus.share.controller;

import com.campus.share.dto.ClaimCreateRequest;
import com.campus.share.dto.ClaimResponse;
import com.campus.share.service.ClaimService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse create(@PathVariable Long itemId, @Valid @RequestBody ClaimCreateRequest request) {
        return claimService.create(itemId, request);
    }

    @GetMapping("/mine")
    public List<ClaimResponse> listMine(@RequestParam Long requesterId) {
        return claimService.listMyClaims(requesterId);
    }

    @GetMapping("/inbox")
    public List<ClaimResponse> listInbox(@RequestParam Long ownerId) {
        return claimService.listInbox(ownerId);
    }

    @PutMapping("/{claimId}/approve")
    public ClaimResponse approve(@PathVariable Long claimId, @RequestParam Long ownerId) {
        return claimService.approve(claimId, ownerId);
    }

    @PutMapping("/{claimId}/reject")
    public ClaimResponse reject(@PathVariable Long claimId, @RequestParam Long ownerId) {
        return claimService.reject(claimId, ownerId);
    }
}

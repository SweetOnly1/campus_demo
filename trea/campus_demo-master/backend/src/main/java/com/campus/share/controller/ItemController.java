package com.campus.share.controller;

import com.campus.share.dto.ItemCreateRequest;
import com.campus.share.dto.ItemResponse;
import com.campus.share.dto.PageResponse;
import com.campus.share.exception.ApiException;
import com.campus.share.security.CustomUserDetails;
import com.campus.share.service.ItemService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ItemResponse create(
            @Valid @RequestPart("item") ItemCreateRequest request,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            Authentication authentication) {
        return itemService.create(currentUserId(authentication), request, imageFile);
    }

    @GetMapping
    public PageResponse<ItemResponse> listAvailable(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return itemService.listAvailable(keyword, category, startDate, endDate, sortBy, sortDirection, page, size);
    }

    @GetMapping("/{itemId}")
    public ItemResponse getPublicById(@PathVariable Long itemId) {
        return itemService.getPublicById(itemId);
    }

    @GetMapping("/categories")
    public List<String> listCategories() {
        return itemService.listCategories();
    }

    @GetMapping("/names")
    public List<String> searchItemNames(@RequestParam(required = false) String keyword) {
        return itemService.searchItemNames(keyword);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public List<ItemResponse> listMine(Authentication authentication) {
        return itemService.listMine(currentUserId(authentication));
    }

    @PutMapping(value = "/{itemId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ItemResponse updateMine(
            @PathVariable Long itemId,
            @Valid @RequestPart("item") ItemCreateRequest request,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            Authentication authentication) {
        return itemService.updateMine(itemId, currentUserId(authentication), request, imageFile);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public void deleteMine(@PathVariable Long itemId, Authentication authentication) {
        itemService.deleteMine(itemId, currentUserId(authentication));
    }

    @PutMapping("/{itemId}/off-shelf")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ItemResponse offShelfMine(@PathVariable Long itemId, Authentication authentication) {
        return itemService.offShelfMine(itemId, currentUserId(authentication));
    }

    @PutMapping("/{itemId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ItemResponse approveItem(@PathVariable Long itemId) {
        return itemService.approveItem(itemId);
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new ApiException("Authentication required");
        }
        return details.getUserId();
    }
}

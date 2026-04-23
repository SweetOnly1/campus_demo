package com.campus.share.controller;

import com.campus.share.dto.ItemMessageCreateRequest;
import com.campus.share.dto.ItemMessageResponse;
import com.campus.share.security.AuthContext;
import com.campus.share.service.ItemMessageService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items/{itemId}/messages")
@RequiredArgsConstructor
public class ItemMessageController {

    private final ItemMessageService itemMessageService;

    @GetMapping
    public List<ItemMessageResponse> list(@PathVariable Long itemId) {
        return itemMessageService.listByItem(itemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemMessageResponse create(
            @PathVariable Long itemId,
            @Valid @RequestBody ItemMessageCreateRequest request,
            Authentication authentication) {
        return itemMessageService.create(itemId, AuthContext.currentUserId(authentication), request);
    }
}

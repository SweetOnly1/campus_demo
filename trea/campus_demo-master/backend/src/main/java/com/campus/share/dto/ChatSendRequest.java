package com.campus.share.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatSendRequest {

    private Long itemId;

    @NotNull
    private Long recipientUserId;

    @NotBlank
    @Size(max = 2000)
    private String messageContent;
}

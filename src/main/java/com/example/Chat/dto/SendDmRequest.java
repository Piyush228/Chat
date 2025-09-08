package com.example.Chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SendDmRequest {
    @NotBlank
    private String toUserArn;

    @NotBlank
    private String content;

    private String type = "STANDARD"; // optional
}

package com.example.Chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SendChannelMessageRequest {
    @NotBlank
    private String channelArn;

    @NotBlank
    private String content;

    private String type = "STANDARD"; // STANDARD | CONTROL (optional)
}

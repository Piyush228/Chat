package com.example.Chat.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ChannelMessageDto {
    private String messageId;
    private String content;
    private String senderArn;
    private String senderName;
    private String type;
    private Instant createdTimestamp;
    private String metadata;
}

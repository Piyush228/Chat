package com.example.Chat.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class DmMessageDto {
    private Long id;
    private String fromUserArn;
    private String toUserArn;
    private String content;
    private String type;
    private Instant createdAt;
}

package com.example.Chat.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ChannelMessagesResponseDto {
    private List<ChannelMessageDto> messages;
    private String nextToken;
}

package com.example.Chat.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PageResponse<T> {
    private List<T> messages;
    private String nextToken; // opaque offset token
}

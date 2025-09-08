package com.example.Chat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SendDmResponse {
    private Long id;
    private String status;
}

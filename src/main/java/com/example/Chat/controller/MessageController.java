package com.example.Chat.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Chat.dto.ChannelMessagesResponseDto;
import com.example.Chat.dto.SendChannelMessageRequest;
import com.example.Chat.service.ChannelMessagingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/channel")
@CrossOrigin(origins = "${frontend.url}")
@RequiredArgsConstructor
public class MessageController {

    private final ChannelMessagingService service;

    // POST /channel/sendMessage
    @PostMapping("/sendMessage")
    public ResponseEntity<?> sendChannelMessage(
            @RequestHeader(value = "X-Chime-Bearer", required = false) String chimeBearerArn,
            @Valid @RequestBody SendChannelMessageRequest req
    ) {
        if (chimeBearerArn == null || chimeBearerArn.isBlank()) {
            return ResponseEntity.badRequest().body("Missing header X-Chime-Bearer");
        }
        String messageId = service.sendChannelMessage(chimeBearerArn, req);
        return ResponseEntity.ok(Map.of("messageId", messageId, "status", "SENT"));
    }

    // GET /channel/messages?channelArn=&limit=&nextToken=
    @GetMapping("/messages")
    public ResponseEntity<ChannelMessagesResponseDto> listChannelMessages(
            @RequestHeader(value = "X-Chime-Bearer", required = false) String chimeBearerArn,
            @RequestParam String channelArn,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String nextToken
    ) {
        if (chimeBearerArn == null || chimeBearerArn.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.listChannelMessages(chimeBearerArn, channelArn, limit, nextToken));
    }
}

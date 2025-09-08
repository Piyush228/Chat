package com.example.Chat.controller;

import com.example.Chat.dto.DmMessageDto;
import com.example.Chat.dto.PageResponse;
import com.example.Chat.dto.SendDmRequest;
import com.example.Chat.dto.SendDmResponse;
import com.example.Chat.service.DmService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dm")
@CrossOrigin(origins = "${frontend.url}")
@RequiredArgsConstructor
public class DmController {

    private final DmService service;

    // POST /dm/sendMessage
    @PostMapping("/sendMessage")
    public ResponseEntity<SendDmResponse> send(
            @RequestHeader("X-User-Arn") String fromUserArn,
            @Valid @RequestBody SendDmRequest req
    ) {
        return ResponseEntity.ok(service.send(fromUserArn, req));
    }

    // GET /dm/messages?toUserArn=&limit=&nextToken=
    @GetMapping("/messages")
    public ResponseEntity<PageResponse<DmMessageDto>> list(
            @RequestHeader("X-User-Arn") String currentUserArn,
            @RequestParam String toUserArn,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String nextToken
    ) {
        return ResponseEntity.ok(service.list(currentUserArn, toUserArn, limit, nextToken));
    }
}

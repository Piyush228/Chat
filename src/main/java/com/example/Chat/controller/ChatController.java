package com.example.Chat.controller;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Chat.dto.ChatMessageResponse;
import com.example.Chat.model.ChatMessageRequest;
import com.example.Chat.service.ChimeChatService;

import software.amazon.awssdk.services.chime.model.SendChannelMessageResponse;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "${frontend.url}")
public class ChatController {

    private final ChimeChatService chatService;

    public ChatController(ChimeChatService chatService) {
        this.chatService = chatService;
    }

    // 1. Create AppInstance
    // @PostMapping("/createappinstance")
    // public ResponseEntity<Map<String, String>> createAppInstance(@RequestParam String companyId) {
    //     String appInstanceArn = chatService.createAppInstance(companyId);
    //     return ResponseEntity.ok(Map.of("appInstanceArn", appInstanceArn));
    // }

    // // 2. Add AppInstanceUser
    // @PostMapping("/addappinstanceuser")
    // public ResponseEntity<Map<String, String>> createAppInstanceUser(@RequestBody UserRequest request) {
    //     String userArn = chatService.createAppInstanceUser(request.getUserId(), request.getUserName(), request.getCompanyId());
    //     return ResponseEntity.ok(Map.of("appInstanceUserArn", userArn));
    // }

    // // 3. Create Group
    // @PostMapping("/group")
    // public ResponseEntity<Map<String, String>> createGroup(@RequestBody GroupRequest request) {
    //     String channelArn = chatService.createGroupChannel(request);
    //     return ResponseEntity.ok(Map.of("channelArn", channelArn));
    // }

    // 4. Create One-to-One Chat
    // @PostMapping("/one-to-one")
    // public ResponseEntity<Map<String, String>> createOneToOne(@RequestBody OneToOneRequest request) {
    //     String channelArn = chatService.createOneToOneChannel(request.getUserId1(), request.getUserId2());
    //     return ResponseEntity.ok(Map.of("channelArn", channelArn));
    // }

    // 5. Send Message
    @PostMapping("/send")
    public ResponseEntity<ChatMessageResponse> sendMessage(@RequestBody ChatMessageRequest message) {
        System.out.println("Received message: " + message.getContent());
        System.out.println("Channel ARN: " + message.getChannelArn());

        SendChannelMessageResponse messageResponse = chatService.sendMessage(
            message.getUserId(),
            message.getUserName(),
            message.getAppInstanceUserArn(),
            message.getChannelArn(),
            message.getChannelMembershipArn(),
            message.getChimeBearerArn(),
            message.getContent()
        );

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedTimestamp = ZonedDateTime.now(ZoneId.of("UTC")).format(formatter);

        ChatMessageResponse response = new ChatMessageResponse();
        response.setMessageId(messageResponse.messageId());
        response.setTimestamp(formattedTimestamp);
        response.setContent(message.getContent());
        response.setChannelArn(messageResponse.channelArn());
        response.setSender(new ChatMessageResponse.Sender(message.getUserId(), message.getUserName()));

        return ResponseEntity.ok(response);
    }

    // 6. Get Messages
    // @GetMapping("/messages")
    // public ResponseEntity<?> getMessages(@RequestParam String channelArn,
    //                                      @RequestParam(required = false) String nextToken) {
    //     return ResponseEntity.ok(chatService.getMessages(channelArn, nextToken));
    // }
} 














// package com.example.Chat.service.controller;

// import java.time.ZoneId;
// import java.time.ZonedDateTime;
// import java.time.format.DateTimeFormatter;

// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.CrossOrigin;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import com.example.Chat.service.dto.ChatMessageResponse;
// import com.example.Chat.service.model.ChatMessageRequest;
// import com.example.Chat.service.service.ChimeChatService;

// import software.amazon.awssdk.services.chime.model.SendChannelMessageResponse;

// @RestController
// @RequestMapping("/api/chat")
// @CrossOrigin(origins = "${frontend.url}")
// public class ChatController {

//     private final ChimeChatService chatService;

//     public ChatController(ChimeChatService chatService) {
//         this.chatService = chatService;
//     }

//     @PostMapping("/createappinstance")
//     public String createAppInstance(@RequestBody String entity) {
//         //TODO: process POST request
        
//         return entity;
//     }


    

//     @PostMapping("/send")
//     public ResponseEntity<ChatMessageResponse> sendMessage(@RequestBody ChatMessageRequest message) {
//         System.out.println("Received message: " + message.getContent());
//         System.out.println("Channel ARN: " + message.getChannelArn());
        
//         SendChannelMessageResponse messageResponse = chatService.sendMessage(
//             message.getUserId(),
//             message.getUserName(),
//             message.getAppInstanceUserArn(),
//             message.getChannelArn(),
//             message.getChannelMembershipArn(),
//             message.getChimeBearerArn(),
//             message.getContent()
//         );

//         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//         String formattedTimestamp = ZonedDateTime.now(ZoneId.of("UTC")).format(formatter);

//         ChatMessageResponse response = new ChatMessageResponse();
//         response.setMessageId(messageResponse.messageId());
//         response.setTimestamp(formattedTimestamp);
//         response.setContent(message.getContent());
//         response.setChannelArn(messageResponse.channelArn());
//         response.setSender(new ChatMessageResponse.Sender(message.getUserId(), message.getUserName()));

//         return ResponseEntity.ok(response);
//         // return ResponseEntity.ok("Message sent successfully");
//     }


// }

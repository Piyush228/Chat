package com.example.Chat.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Chat.dto.ChannelRequest;
import com.example.Chat.dto.ChannelSummaryDto;
import com.example.Chat.dto.OneToOneChannelRequest;
import com.example.Chat.service.ChannelService;

@RestController
@RequestMapping("/channel")
@CrossOrigin(origins = "${frontend.url}")
public class ChannelController {

    private final ChannelService channelService;

    public ChannelController(ChannelService channelService) {
        this.channelService = channelService;
    }

    @PostMapping("/create")
    public String createChannel(@RequestBody ChannelRequest request) {
        System.err.println("Hello from createChannel");
        System.out.println("Received channel creation request: " + request);
        String name = request.getName();
        String mode = request.getMode();
        String privacy = request.getPrivacy();
        String chimeBearerArn = request.getChimeBearerArn();

        System.out.println("\n\nMode: " + mode + ", Privacy: " + privacy + ", Chime Bearer ARN: " + chimeBearerArn);

        // NEW: add members immediately if provided
        String arn;
        if (request.getUsers() != null && !request.getUsers().isEmpty()) {
            arn = channelService.createChannel(name, mode, privacy, chimeBearerArn, request.getUsers());
        } else {
            arn = channelService.createChannel(name, mode, privacy, chimeBearerArn);
        }

        System.out.println("\n\nChannel created with ARN: " + arn);
        return arn;
    }

    // 1. Create Channel

    // @PostMapping("/create")
    // public String createChannel(@RequestBody ChannelRequest request) {
    //     System.err.println("Hello from createChannel");
    //     System.out.println("Received channel creation request: " + request);
    //     String name = request.getName();
    //     String mode = request.getMode();
    //     String privacy = request.getPrivacy();
    //     String chimeBearerArn = request.getChimeBearerArn();

    //     System.out.println("\n\nMode: " + mode + ", Privacy: " + privacy + ", Chime Bearer ARN: " + chimeBearerArn);
    //     String arn = channelService.createChannel(name, mode, privacy, chimeBearerArn);
    //     System.out.println("\n\nChannel created with ARN: " + arn);
    //     return arn;
    // }


    @DeleteMapping("/delete")
    public String deleteChannel(@RequestParam String channelArn,
                                @RequestParam String chimeBearerArn) {
        String arn = channelService.deleteChannel(channelArn, chimeBearerArn);  // here handle case if channelArn is null or empty or already deleted
        System.out.println("Channel deleted with ARN: " + arn);
        return arn;
    }

    @GetMapping("/listAll")
    public List<ChannelSummaryDto> listAllChannels(@RequestParam String chimeBearerArn) {
        return channelService.listAllChannels(chimeBearerArn);
    }

    @GetMapping("/listUserChannels")
    public List<ChannelSummaryDto> listUserChannels(@RequestParam String appInstanceUserArn) {
        return channelService.listUserChannels(appInstanceUserArn);
    }

    @PostMapping("/addMember")
    public String addMember(
            @RequestParam String channelArn,
            @RequestParam String memberArn,
            @RequestParam String chimeBearerArn // must be creator/moderator of the channel
    ) {
        return channelService.createChannelMembership(channelArn, memberArn, chimeBearerArn);
    }

    // @PostMapping("/channel/createOneToOne")
    // public ResponseEntity<Map<String, String>> createOneToOne(@RequestBody OneToOneChannelRequest req) {
    //     String channelArn = channelService.createOrGetOneToOneChannel(
    //         req.getInviterArn(), 
    //         req.getInviteeArn(), 
    //         req.getChannelName()
    //     );

    //     Map<String, String> response = new HashMap<>();
    //     response.put("channelArn", channelArn);
    //     response.put("name", req.getChannelName());
    //     return ResponseEntity.ok(response);
    // }

    @PostMapping("/createOneToOne")
    public String createOneToOne(@RequestBody OneToOneChannelRequest req) {
        System.out.println("Creating one-to-one channel with request: " + req);
        System.out.println("Inviter ARN: " + req.getInviterArn()); 
        System.out.println("Invitee ARN: " + req.getInviteeArn());
        System.out.println("Channel Name: " + req.getChannelName());
        
        String channel = channelService.createOrGetOneToOneChannel(req.getInviterArn(), req.getInviteeArn(), req.getChannelName());
        return channel;

        // return ResponseEntity.ok(ChannelResponse.builder()
        //     .name(channel.name())
        //     .channelArn(channel.channelArn())
        //     .build());
    }

}

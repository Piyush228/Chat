package com.example.Chat.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Chat.dto.ChannelSummaryDto;
import com.example.Chat.service.ChannelService;

@RestController
@RequestMapping("/channel")
@CrossOrigin(origins = "${frontend.url}")
public class ChannelController {

    private final ChannelService channelService;

    public ChannelController(ChannelService channelService) {
        this.channelService = channelService;
    }
    // 1. Create Channel
    @PostMapping("/create")
    public String createChannel(@RequestParam String name,
                                @RequestParam String mode,
                                @RequestParam String privacy,
                                @RequestParam String chimeBearerArn) {
        String arn = channelService.createChannel(name, mode, privacy, chimeBearerArn);
        System.out.println("Channel created with ARN: " + arn);
        return arn;
    }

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
}

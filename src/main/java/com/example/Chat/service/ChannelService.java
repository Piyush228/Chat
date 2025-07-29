package com.example.Chat.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.Chat.dto.ChannelSummaryDto;

import software.amazon.awssdk.services.chime.ChimeClient;
import software.amazon.awssdk.services.chime.model.AppInstanceUserMembershipSummary;
import software.amazon.awssdk.services.chime.model.ChannelMembershipForAppInstanceUserSummary;
import software.amazon.awssdk.services.chime.model.ChannelMembershipSummary;
import software.amazon.awssdk.services.chime.model.ChannelMode;
import software.amazon.awssdk.services.chime.model.ChannelPrivacy;
import software.amazon.awssdk.services.chime.model.ChannelSummary;
import software.amazon.awssdk.services.chime.model.CreateChannelRequest;
import software.amazon.awssdk.services.chime.model.CreateChannelResponse;
import software.amazon.awssdk.services.chime.model.DeleteChannelRequest;
import software.amazon.awssdk.services.chime.model.ListChannelMembershipsForAppInstanceUserRequest;
import software.amazon.awssdk.services.chime.model.ListChannelMembershipsRequest;
import software.amazon.awssdk.services.chime.model.ListChannelsRequest;

@Service
public class ChannelService {

    private final ChimeClient chimeClient;
    
    @Value("${aws.chime.appInstanceArn}")
    private String appInstanceArn;

    public ChannelService(ChimeClient chimeClient) {
        this.chimeClient = chimeClient;
    }

    // 1. Create Channel
    @SuppressWarnings("deprecation")
    public String createChannel(String name, String mode, String privacy, String chimeBearerArn) {
        CreateChannelRequest request = CreateChannelRequest.builder()
                .appInstanceArn(appInstanceArn)
                .name(name)
                .mode(ChannelMode.fromValue(mode.toUpperCase()))
                .privacy(ChannelPrivacy.fromValue(privacy.toUpperCase()))
                .chimeBearer(chimeBearerArn)
                .build();
        CreateChannelResponse result = chimeClient.createChannel(request);
        return result.channelArn();
    }

    // 2. Delete Channel
    @SuppressWarnings("deprecation")
    public String deleteChannel(String channelArn, String chimeBearerArn) {
        DeleteChannelRequest request = DeleteChannelRequest.builder()
                .channelArn(channelArn)
                .chimeBearer(chimeBearerArn)
                .build();
        chimeClient.deleteChannel(request);
        return channelArn;
    }

    // 3. List all channels in the AppInstance
    @SuppressWarnings("deprecation")
    public List<ChannelSummaryDto> listAllChannels(String chimeBearerArn) {
        ListChannelsRequest request = ListChannelsRequest.builder()
                .appInstanceArn(appInstanceArn)
                .chimeBearer(chimeBearerArn)
                .build();

        List<ChannelSummary> channels = chimeClient.listChannels(request).channels();

        return channels.stream().map(channel -> {
            ChannelSummaryDto dto = new ChannelSummaryDto();
            dto.setName(channel.name());
            dto.setChannelArn(channel.channelArn());
            dto.setMode(channel.modeAsString());
            dto.setPrivacy(channel.privacyAsString());
            dto.setLastMessageTimestamp(
                channel.lastMessageTimestamp() != null 
                    ? channel.lastMessageTimestamp().toString()
                    : null
            );
            return dto;
        }).collect(Collectors.toList());
    }


    @SuppressWarnings("deprecation")
    public List<ChannelSummaryDto> listUserChannels(String appInstanceUserArn) {
        ListChannelMembershipsForAppInstanceUserRequest request =
            ListChannelMembershipsForAppInstanceUserRequest.builder()
                .appInstanceUserArn(appInstanceUserArn)
                .chimeBearer(appInstanceUserArn)
                .build();

        List<ChannelMembershipForAppInstanceUserSummary> memberships =
            chimeClient.listChannelMembershipsForAppInstanceUser(request).channelMemberships();

        return memberships.stream().map(membership -> {
            ChannelSummary channel = membership.channelSummary();
            AppInstanceUserMembershipSummary userSummary = membership.appInstanceUserMembershipSummary();

            ChannelSummaryDto dto = new ChannelSummaryDto();
            dto.setName(channel.name());
            dto.setChannelArn(channel.channelArn());
            dto.setMode(channel.modeAsString());
            dto.setPrivacy(channel.privacyAsString());
            dto.setLastMessageTimestamp(channel.lastMessageTimestamp() != null 
                ? channel.lastMessageTimestamp().toString() 
                : null);
            dto.setMembershipType(userSummary.typeAsString());
            return dto;
        }).collect(Collectors.toList());
    }



    // @SuppressWarnings("deprecation")
    // public List<ChannelSummary> listAllChannels(String chimeBearerArn) {
    //     ListChannelsRequest request = ListChannelsRequest.builder()
    //             .appInstanceArn(appInstanceArn)
    //             .chimeBearer(chimeBearerArn)
    //             .build();
    //     System.out.println("Listing all channels for AppInstance: " + appInstanceArn);
    //     System.out.println("Chime Bearer ARN: " + chimeBearerArn);  
    //     System.out.println("\n\n\nRequest: " + request);
    //     System.out.println("\n\n LISTING CHANNELS" + chimeClient.listChannels(request).channels());
    //     return chimeClient.listChannels(request).channels();
    // }

    // 4. List all memberships for a channel
    // @SuppressWarnings("deprecation")
    // public List<ChannelMembershipSummary> listUserChannels(String appInstanceUserArn, String chimeBearerArn) {
    //     ListChannelMembershipsRequest request = ListChannelMembershipsRequest.builder()
    //             .appInstanceUserArn(appInstanceUserArn)
    //             .chimeBearer(chimeBearerArn)
    //             .build();

    //     return chimeClient.listChannelMemberships(request).channelMemberships();
    // }

    // @SuppressWarnings("deprecation")
    // public List<ChannelMembershipForAppInstanceUserSummary> listUserChannels(String appInstanceUserArn, String chimeBearerArn) {
    //     ListChannelMembershipsForAppInstanceUserRequest request =
    //         ListChannelMembershipsForAppInstanceUserRequest.builder()
    //             .appInstanceUserArn(appInstanceUserArn)
    //             .chimeBearer(chimeBearerArn)
    //             .build();
    //     System.out.println("\n\n List CHANNEL MEMBERSHIPS for AppInstanceUser: " + chimeClient.listChannelMembershipsForAppInstanceUser(request)
    //                     .channelMemberships() + "\n\n\n");
    //     return chimeClient.listChannelMembershipsForAppInstanceUser(request)
    //                     .channelMemberships();
    // }


    // 5. List memberships for a specific channel
    @SuppressWarnings("deprecation")
    public List<ChannelMembershipSummary> listChannelMemberships(String channelArn, String chimeBearerArn) {
        ListChannelMembershipsRequest request = ListChannelMembershipsRequest.builder()
                .channelArn(channelArn)
                .chimeBearer(chimeBearerArn)
                .build();

        return chimeClient.listChannelMemberships(request).channelMemberships();
    }
}

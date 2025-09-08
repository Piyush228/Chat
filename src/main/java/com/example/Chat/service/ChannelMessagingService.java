package com.example.Chat.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.Chat.dto.ChannelMessageDto;
import com.example.Chat.dto.ChannelMessagesResponseDto;
import com.example.Chat.dto.SendChannelMessageRequest;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.services.chimesdkmessaging.ChimeSdkMessagingClient;
import software.amazon.awssdk.services.chimesdkmessaging.model.ChannelMessagePersistenceType;
import software.amazon.awssdk.services.chimesdkmessaging.model.ChannelMessageType;
import software.amazon.awssdk.services.chimesdkmessaging.model.ListChannelMessagesResponse;
import software.amazon.awssdk.services.chimesdkmessaging.model.SendChannelMessageResponse;
import software.amazon.awssdk.services.chimesdkmessaging.model.SortOrder;

@Service
@RequiredArgsConstructor
public class ChannelMessagingService {

    private final ChimeSdkMessagingClient messagingClient;

    public String sendChannelMessage(String chimeBearerArn, SendChannelMessageRequest req) {
        SendChannelMessageResponse resp = messagingClient.sendChannelMessage(builder -> builder
                .channelArn(req.getChannelArn())
                .chimeBearer(chimeBearerArn)
                .content(req.getContent())
                .type(ChannelMessageType.fromValue(req.getType() == null ? "STANDARD" : req.getType()))
                .persistence(ChannelMessagePersistenceType.PERSISTENT)
                .clientRequestToken(UUID.randomUUID().toString())
        );
        return resp.messageId();
    }

    public ChannelMessagesResponseDto listChannelMessages(String chimeBearerArn, String channelArn, Integer limit, String nextToken) {
        ListChannelMessagesResponse resp = messagingClient.listChannelMessages(builder -> builder
                .channelArn(channelArn)
                .chimeBearer(chimeBearerArn)
                .maxResults(limit == null ? 50 : limit)
                .nextToken(nextToken)
                .sortOrder(SortOrder.DESCENDING) 
        );

        List<ChannelMessageDto> items = resp.channelMessages().stream().map(m -> ChannelMessageDto.builder()
                .messageId(m.messageId())
                .content(m.content())
                .senderArn(m.sender() != null ? m.sender().arn() : null)
                .senderName(m.sender() != null ? m.sender().name() : null)
                .type(m.typeAsString())
                .createdTimestamp(m.createdTimestamp())
                .metadata(m.metadata())
                .build()
        ).toList();

        return ChannelMessagesResponseDto.builder()
                .messages(items)
                .nextToken(resp.nextToken())
                .build();
    }
}

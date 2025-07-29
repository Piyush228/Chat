package com.example.Chat.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.chime.ChimeClient;
import software.amazon.awssdk.services.chime.model.ChannelMembershipType;
import software.amazon.awssdk.services.chime.model.ChannelMessagePersistenceType;
import software.amazon.awssdk.services.chime.model.ChannelMessageType;
import software.amazon.awssdk.services.chime.model.ChannelMode;
import software.amazon.awssdk.services.chime.model.ChannelPrivacy;
import software.amazon.awssdk.services.chime.model.ChimeException;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceUserRequest;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceUserResponse;
import software.amazon.awssdk.services.chime.model.CreateChannelMembershipRequest;
import software.amazon.awssdk.services.chime.model.CreateChannelMembershipResponse;
import software.amazon.awssdk.services.chime.model.CreateChannelRequest;
import software.amazon.awssdk.services.chime.model.CreateChannelResponse;
import software.amazon.awssdk.services.chime.model.SendChannelMessageRequest;
import software.amazon.awssdk.services.chime.model.SendChannelMessageResponse;

@Service
public class ChimeChatService {

    private final ChimeClient chimeClient;

    @Value("${aws.chime.appInstanceArn}")
    private String appInstanceArn;

    public ChimeChatService(ChimeClient chimeClient) {
        this.chimeClient = chimeClient;
    }

    @SuppressWarnings("deprecation")
    /**
     * Creates a new AppInstanceUser in the specified AppInstance.
     * This function "registers" a user in your Chime chat app (AppInstance)
     * You need this to let someone participate in chat (send/receive messages).
     * 
     * @param appInstanceArn The ARN of the AppInstance where the user will be created.
     * @param userId         A unique identifier for the user (must be unique within the AppInstance).
     * @param userName       The name of the user.
     * @return The ARN of the created AppInstanceUser.
     */
    public String createAppInstanceUser(String userId, String userName) {
        try {
            System.out.println("Creating AppInstanceUser with ID: " + userId + " and Name: " + userName);
            System.out.println("Using AppInstance ARN: " + appInstanceArn);
            CreateAppInstanceUserRequest request = CreateAppInstanceUserRequest.builder()
                    .appInstanceArn(appInstanceArn)
                    .appInstanceUserId(userId) // Must be unique in the AppInstance
                    .name(userName)
                    .metadata("metadata-" + UUID.randomUUID()) // optional
                    .build();

            CreateAppInstanceUserResponse response = chimeClient.createAppInstanceUser(request);
            return response.appInstanceUserArn(); // full ARN like: arn:aws:chime:...:user/xyz

        } catch (ChimeException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to create AppInstanceUser: " + e.awsErrorDetails().errorMessage());
        }
    }

    @SuppressWarnings("deprecation")
    /**
     * Creates a new channel in the specified AppInstance.
     * This function creates a chat room for video calls.
     * 
     * @param moderatorArn The ARN of the user who will moderate the channel.
     * @return The ARN of the created channel.
     */
    public String createChannel(String moderatorArn) {
        CreateChannelRequest request = CreateChannelRequest.builder()
                .appInstanceArn(appInstanceArn)
                .name("video-call-chat-room")
                .mode(ChannelMode.UNRESTRICTED) //UNRESTRICTED (anyone can join) or RESTRICTED (only invited)
                .privacy(ChannelPrivacy.PUBLIC) // PRIVATE (only invited users can see) or PUBLIC (anyone can see)
                .chimeBearer(moderatorArn)
                .build();

        CreateChannelResponse response = chimeClient.createChannel(request);
        return response.channelArn();
    }

    @SuppressWarnings("deprecation")
    /**
     * Creates a channel membership for a user in the specified channel.
     * This function adds a user to the chat room so they can send/receive messages.
     * 
     * @param channelArn   The ARN of the channel where the user will be added.
     * @param memberArn    The ARN of the user being added to the channel.
     * @param appInstanceUserId The ID of the user in the AppInstance.
     * @return A message indicating success or failure.
     */
    public String createChannelMembership(String channelArn, String memberArn, String chimeBearerArn) {
        try {
            CreateChannelMembershipRequest request = CreateChannelMembershipRequest.builder()
                    .channelArn(channelArn)
                    .memberArn(memberArn)                 // The user you want to add
                    .type(ChannelMembershipType.DEFAULT) // or HIDDEN
                    .chimeBearer(chimeBearerArn)         // The user performing the action
                    .build();

            CreateChannelMembershipResponse response = chimeClient.createChannelMembership(request);
            System.err.println("Channel membership created for: " + memberArn);
            System.err.println("Response of createChannelMembership: " + response.toString());
            return response.channelArn(); // Returns the ARN of the channel

        } catch (ChimeException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to add member to channel: " + e.awsErrorDetails().errorMessage());
        }
    }


    /**
     * Sends a message to the specified channel.
     * This function is used to send chat messages in the video call chat room.
     * 
     * @param channelArn The ARN of the channel where the message will be sent.
     * @param senderArn  The ARN of the user sending the message.
     * @param content    The content of the message.
     */
    @SuppressWarnings("deprecation")
    public SendChannelMessageResponse sendMessage(String userId, String userName, String appInstanceUserArn,
                            String channelArn, String channelMembershipArn, String chimeBearerArn,
                            String message) {

        try {
            // Step 1: Create AppInstanceUser if missing
            if (appInstanceUserArn == null || appInstanceUserArn.isBlank()) {
                appInstanceUserArn = createAppInstanceUser(userId, userName);
                System.out.println("✅ \n\n Created AppInstanceUser: " + appInstanceUserArn);
            }

            boolean isNewChannel = false;

            // Step 2: Create Channel if missing
            if (channelArn == null || channelArn.isBlank()) {
                channelArn = createChannel(appInstanceUserArn);
                isNewChannel = true;
                System.out.println("✅ \n\n Created Channel: " + channelArn);
            }

            // Step 3: Create Membership (3 cases):
            // Case 1: First user — channel just created → auto add self
            // Case 2: Membership is missing → add using chimeBearer
            if (channelMembershipArn == null || channelMembershipArn.isBlank()) {
                if (isNewChannel) {
                    // Self-join (creator)
                    String reponse = createChannelMembership(channelArn, appInstanceUserArn, appInstanceUserArn);
                    System.out.println("Channel membership created: " + reponse);
                    System.out.println("✅ First user auto-joined channel.");
                } else {
                    // chimeBearer is required to add others
                    if (chimeBearerArn == null || chimeBearerArn.isBlank()) {
                        throw new IllegalArgumentException("chimeBearerArn is required to add user to existing channel.");
                    }
                    String reponse = createChannelMembership(channelArn, appInstanceUserArn, chimeBearerArn);
                    System.out.println("Channel membership created: " + reponse);
                    System.out.println("✅ Added user to channel using bearer: " + chimeBearerArn);
                }
            } else {
                System.out.println("ℹ️ Channel membership already exists. Skipping creation.");
            }

            // Step 4: Send message using self ARN
            SendChannelMessageRequest request = SendChannelMessageRequest.builder()
                    .channelArn(channelArn)
                    .content(message)
                    .persistence(ChannelMessagePersistenceType.PERSISTENT)
                    .type(ChannelMessageType.STANDARD)
                    .chimeBearer(appInstanceUserArn) // Sender must use their own ARN here
                    .build();

            SendChannelMessageResponse messageResponse = chimeClient.sendChannelMessage(request);
            System.out.println("\n\n\n ########################## \nMessage sent by: " + userId);
            System.out.println("Message ID: " + messageResponse.messageId());
            System.out.println("Sender ARN: " + appInstanceUserArn);
            System.out.println("Sender Name: " + userName);
            System.out.println("Message Content: " + message);
            System.err.println("AppInstanceUser ARN: " + appInstanceUserArn);
            System.out.println("Channel Membership ARN: " + channelMembershipArn);
            System.out.println("Channel ARN: " + channelArn);
            System.out.println("Chime Bearer ARN: " + chimeBearerArn);
            System.out.println("Message Response: " + messageResponse.toString());
            System.out.println(" ########################## \n\n\n");
            
            return messageResponse;

        } catch (ChimeException e) {
            e.printStackTrace();
            throw new RuntimeException("❌ Failed to send message: " + e.awsErrorDetails().errorMessage());
        }
    }


    // @SuppressWarnings("deprecation")
    // public void sendMessage(String channelArn, String senderArn, String content) {
    //     SendChannelMessageRequest request = SendChannelMessageRequest.builder()
    //             .channelArn(channelArn)
    //             .content(content)
    //             .persistence(ChannelMessagePersistenceType.PERSISTENT)
    //             .type(ChannelMessageType.STANDARD)
    //             .chimeBearer(senderArn)
    //             .build();

    //     chimeClient.sendChannelMessage(request);
    // }

}

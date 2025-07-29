package com.example.Chat.dto;

import java.io.Serializable;

public class ChatMessageResponse implements Serializable {
    private String messageId;
    private String timestamp;
    private Sender sender;
    private String content;
    private String channelArn;

    public ChatMessageResponse() {}

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public Sender getSender() {
        return sender;
    }

    public void setSender(Sender sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getChannelArn() {
        return channelArn;
    }

    public void setChannelArn(String channelArn) {
        this.channelArn = channelArn;
    }

    // Nested static class for Sender
    public static class Sender {
        private String userId;
        private String userName;

        public Sender() {}

        public Sender(String userId, String userName) {
            this.userId = userId;
            this.userName = userName;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }
    }
}

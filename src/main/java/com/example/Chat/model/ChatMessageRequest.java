package com.example.Chat.model;

public class ChatMessageRequest {
    private String userId;
    private String userName;
    private String appInstanceUserArn;
    private String channelArn;
    private String channelMembershipArn;
    private String chimeBearerArn;
    private String content;

    // Getters and Setters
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

    public String getAppInstanceUserArn() {
        return appInstanceUserArn;
    }

    public void setAppInstanceUserArn(String appInstanceUserArn) {
        this.appInstanceUserArn = appInstanceUserArn;
    }

    public String getChannelArn() {
        return channelArn;
    }

    public void setChannelArn(String channelArn) {
        this.channelArn = channelArn;
    }

    public String getChannelMembershipArn() {
        return channelMembershipArn;
    }

    public void setChannelMembershipArn(String channelMembershipArn) {
        this.channelMembershipArn = channelMembershipArn;
    }

    public String getChimeBearerArn() {
        return chimeBearerArn;
    }

    public void setChimeBearerArn(String chimeBearerArn) {
        this.chimeBearerArn = chimeBearerArn;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}

package com.example.Chat.dto;

public class OneToOneChannelRequest {
    private String inviterArn;
    private String inviteeArn;
    private String channelName;

    public String getInviterArn() {
        return inviterArn;
    }
    public void setInviterArn(String inviterArn) {
        this.inviterArn = inviterArn;
    }
    public String getInviteeArn() {
        return inviteeArn;
    }
    public void setInviteeArn(String inviteeArn) {
        this.inviteeArn = inviteeArn;
    }
    public String getChannelName() {
        return channelName;
    }
    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }
}

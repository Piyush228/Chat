package com.example.Chat.dto;

import java.util.List;

public class ChannelRequest {
    private String name;
    private String mode;           // UNRESTRICTED | RESTRICTED
    private String privacy;        // PUBLIC | PRIVATE
    private String chimeBearerArn; // creator / performing user
    private List<String> users;    // NEW: members to add after creation

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getPrivacy() { return privacy; }
    public void setPrivacy(String privacy) { this.privacy = privacy; }

    public String getChimeBearerArn() { return chimeBearerArn; }
    public void setChimeBearerArn(String chimeBearerArn) { this.chimeBearerArn = chimeBearerArn; }

    public List<String> getUsers() { return users; }
    public void setUsers(List<String> users) { this.users = users; }

    @Override
    public String toString() {
        return "ChannelRequest{" +
                "name='" + name + '\'' +
                ", mode='" + mode + '\'' +
                ", privacy='" + privacy + '\'' +
                ", chimeBearerArn='" + chimeBearerArn + '\'' +
                ", users=" + users +
                '}';
    }
}

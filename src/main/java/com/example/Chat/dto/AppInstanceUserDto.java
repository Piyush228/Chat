package com.example.Chat.dto;

public class AppInstanceUserDto {
    private String name;
    private String userId;
    private String userArn;
    // private String createdTimestamp;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserArn() {
        return userArn;
    }

    public void setUserArn(String userArn) {
        this.userArn = userArn;
    }

    // public String getCreatedTimestamp() {
    //     return createdTimestamp;
    // }

    // public void setCreatedTimestamp(String createdTimestamp) {
    //     this.createdTimestamp = createdTimestamp;
    // }

}

package com.example.Chat.dto;

public class AppInstanceSummaryDto {
    private String appInstanceArn;
    private String name;
    
    public String getAppInstanceArn() {
        return appInstanceArn;
    }

    public void setAppInstanceArn(String appInstanceArn) {
        this.appInstanceArn = appInstanceArn;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
}

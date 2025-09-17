package com.example.Chat.dto;

public class AppInstanceUserDto {
    private String userId;
    private String userArn;
    private String name;

    // Metadata fields
    private String position;      // default: Member
    private String managerName;   // default: None
    private String profilePhoto;  // built from CDN base + userId + ".jpg"

    // Optional: raw metadata blob from Chime
    private String metadata;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserArn() { return userArn; }
    public void setUserArn(String userArn) { this.userArn = userArn; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    public String getProfilePhoto() { return profilePhoto; }
    public void setProfilePhoto(String profilePhoto) { this.profilePhoto = profilePhoto; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
}

package com.example.Chat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "company_cognito_config")
public class CompanyCognitoConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", unique = true, nullable = false)
    private String companyId;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "user_pool_id", nullable = false)
    private String userPoolId;

    @Column(name = "app_client_id", nullable = false)
    private String appClientId;

    @Column(name = "identity_pool_id", nullable = false)
    private String identityPoolId;

    @Column(name = "app_instance")
    private String appInstanceArn;

    // ✅ Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getUserPoolId() { return userPoolId; }
    public void setUserPoolId(String userPoolId) { this.userPoolId = userPoolId; }

    public String getAppClientId() { return appClientId; }
    public void setAppClientId(String appClientId) { this.appClientId = appClientId; }

    public String getIdentityPoolId() { return identityPoolId; }
    public void setIdentityPoolId(String identityPoolId) { this.identityPoolId = identityPoolId; }

    public String getAppInstanceArn() { return appInstanceArn; }
    public void setAppInstanceArn(String appInstanceArn) { this.appInstanceArn = appInstanceArn; }
}

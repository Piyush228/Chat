package com.example.Chat.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Chat.dto.CompanyCognitoInstance;
import com.example.Chat.entity.CompanyCognitoConfig;
import com.example.Chat.repository.CompanyRepository;

@Service
public class CompanyService {
    
    private final CompanyRepository companyRepository;

    @Autowired
    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public CompanyCognitoInstance getCompanyConfig(String companyName) {
        CompanyCognitoConfig config = companyRepository.findByCompanyName(companyName)
                .orElseThrow(() -> new RuntimeException("Company not found: " + companyName));

        CompanyCognitoInstance dto = new CompanyCognitoInstance();
        dto.setCompanyName(config.getCompanyName());
        dto.setUserPoolId(config.getUserPoolId());
        dto.setAppClientId(config.getAppClientId());
        dto.setIdentityPoolId(config.getIdentityPoolId());
        dto.setAppInstanceArn(config.getAppInstanceArn());

        return dto;
    }
}

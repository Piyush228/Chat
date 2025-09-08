package com.example.Chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Chat.dto.CompanyCognitoInstance;
import com.example.Chat.service.CompanyService;

@RestController
@RequestMapping("/company")
@CrossOrigin(origins = "${frontend.url}")
public class CompanyController {
    
    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }
    
    @PostMapping("/getCompanyConfig")
    public ResponseEntity<CompanyCognitoInstance> getCompanyConfig(@RequestParam String companyName) {
        System.err.println("\n\n\nFetching config for company: " + companyName + "\n\n\n");
        return ResponseEntity.ok(companyService.getCompanyConfig(companyName));
    }
}

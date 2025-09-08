package com.example.Chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Chat.entity.CompanyCognitoConfig;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<CompanyCognitoConfig, Long> {
    Optional<CompanyCognitoConfig> findByCompanyName(String companyName);
}

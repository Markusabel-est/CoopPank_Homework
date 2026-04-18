package com.cooppank.loanapproval.repository;

import com.cooppank.loanapproval.domain.LoanApplication;
import com.cooppank.loanapproval.domain.RequestStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {
    boolean existsByPersonalCodeAndStatusIn(String personalCode, List<RequestStatus> statuses);
}
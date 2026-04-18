package com.cooppank.loanapproval.controller;

import com.cooppank.loanapproval.domain.LoanApplication;
import com.cooppank.loanapproval.dto.CreateLoanApplicationRequest;
import com.cooppank.loanapproval.dto.LoanApplicationDetailResponse;
import com.cooppank.loanapproval.dto.LoanApplicationResponse;
import com.cooppank.loanapproval.dto.RejectLoanApplicationRequest;
import com.cooppank.loanapproval.service.LoanApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loan-applications")
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    public LoanApplicationController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplicationResponse create(@Valid @RequestBody CreateLoanApplicationRequest request) {
        LoanApplication saved = loanApplicationService.create(request);
        return toResponse(saved);
    }

    @GetMapping
    public List<LoanApplicationResponse> list() {
        return loanApplicationService.list().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanApplicationDetailResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(loanApplicationService.getById(id));
    }

    @PostMapping("/{id}/approve")
    @ResponseStatus(HttpStatus.OK)
    public void approve(@PathVariable UUID id){
        loanApplicationService.approve(id);
    }

    @PostMapping("/{id}/reject")
    @ResponseStatus(HttpStatus.OK)
    public void reject(@PathVariable UUID id,  @Valid @RequestBody RejectLoanApplicationRequest request){
        loanApplicationService.reject(id, request.reason());
    }

    private LoanApplicationResponse toResponse(LoanApplication application) {
        return new LoanApplicationResponse(
            application.getId(),
            application.getFirstName(),
            application.getLastName(),
            application.getPersonalCode(),
            application.getLoanPeriodMonths(),
            application.getInterestMargin(),
            application.getBaseInterestRate(),
            application.getLoanAmount(),
            application.getStatus(),
            application.getRejectionReason(),
            application.getCreatedAt()
        );
    }
}

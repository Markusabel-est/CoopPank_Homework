package com.cooppank.loanapproval.dto;

import com.cooppank.loanapproval.domain.RejectionReason;
import jakarta.validation.constraints.NotNull;

public record RejectLoanApplicationRequest(
    @NotNull RejectionReason reason
) {}
package com.cooppank.loanapproval.dto;

import com.cooppank.loanapproval.domain.RejectionReason;
import com.cooppank.loanapproval.domain.RequestStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record LoanApplicationDetailResponse(
    UUID id,
    String firstName,
    String lastName,
    String personalCode,
    Integer loanPeriodMonths,
    BigDecimal interestMargin,
    BigDecimal baseInterestRate,
    BigDecimal loanAmount,
    RequestStatus status,
    RejectionReason rejectionReason,
    LocalDateTime createdAt,
    List<PaymentScheduleItemResponse> paymentSchedule
) {}

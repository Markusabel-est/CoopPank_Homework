package com.cooppank.loanapproval.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentScheduleItemResponse(
    Integer installmentNumber,
    LocalDate paymentDate,
    BigDecimal paymentAmount,
    BigDecimal principalAmount,
    BigDecimal interestAmount,
    BigDecimal remainingBalance
) {}

package com.cooppank.loanapproval.dto;

import com.cooppank.loanapproval.validation.ValidEstonianPersonalCode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateLoanApplicationRequest(
    @NotBlank @Size(max = 32) String firstName,
    @NotBlank @Size(max = 32) String lastName,
    @NotBlank @ValidEstonianPersonalCode String personalCode,
    @NotNull @Min(6) @Max(360) Integer loanPeriodMonths,
    @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal interestMargin,
    @NotNull BigDecimal baseInterestRate,
    @NotNull @DecimalMin(value = "5000.0", inclusive = true) BigDecimal loanAmount
) {
}

package com.cooppank.loanapproval.repository;

import com.cooppank.loanapproval.domain.LoanApplication;
import com.cooppank.loanapproval.domain.PaymentScheduleItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentScheduleItemRepository extends JpaRepository<PaymentScheduleItem, Long> {
    List<PaymentScheduleItem> findByLoanApplicationOrderByInstallmentNumber(LoanApplication application);
}

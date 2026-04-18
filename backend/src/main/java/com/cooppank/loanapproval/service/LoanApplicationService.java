package com.cooppank.loanapproval.service;

import com.cooppank.loanapproval.domain.LoanApplication;
import com.cooppank.loanapproval.domain.PaymentScheduleItem;
import com.cooppank.loanapproval.domain.RejectionReason;
import com.cooppank.loanapproval.domain.RequestStatus;
import com.cooppank.loanapproval.dto.CreateLoanApplicationRequest;
import com.cooppank.loanapproval.dto.LoanApplicationDetailResponse;
import com.cooppank.loanapproval.dto.PaymentScheduleItemResponse;
import com.cooppank.loanapproval.repository.LoanApplicationRepository;
import com.cooppank.loanapproval.repository.PaymentScheduleItemRepository;
import com.cooppank.loanapproval.validation.EstonianPersonalCodeValidator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoanApplicationService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final PaymentScheduleItemRepository paymentScheduleItemRepository;
    private final int maxCustomerAge;

    public LoanApplicationService(
            LoanApplicationRepository loanApplicationRepository,
            PaymentScheduleItemRepository paymentScheduleItemRepository,
            @Value("${loan-approval.max-customer-age}") int maxCustomerAge) {
        this.loanApplicationRepository = loanApplicationRepository;
        this.paymentScheduleItemRepository = paymentScheduleItemRepository;
        this.maxCustomerAge = maxCustomerAge;
    }

    public LoanApplication create(CreateLoanApplicationRequest request) {
        boolean hasActiveApplication = loanApplicationRepository.existsByPersonalCodeAndStatusIn(
                request.personalCode(),
                List.of(RequestStatus.SUBMITTED, RequestStatus.IN_REVIEW)
        );
        if (hasActiveApplication) {
            throw new IllegalStateException("Customer already has an active loan application");
        }

        LoanApplication application = new LoanApplication();
        application.setId(UUID.randomUUID());
        application.setFirstName(request.firstName());
        application.setLastName(request.lastName());
        application.setPersonalCode(request.personalCode());
        application.setLoanPeriodMonths(request.loanPeriodMonths());
        application.setInterestMargin(request.interestMargin());
        application.setBaseInterestRate(request.baseInterestRate());
        application.setLoanAmount(request.loanAmount());
        application.setCreatedAt(LocalDateTime.now());

        LocalDate birthDate = EstonianPersonalCodeValidator.extractBirthDate(request.personalCode());
        int age = Period.between(birthDate, LocalDate.now()).getYears();

        if (age > maxCustomerAge) {
            application.setStatus(RequestStatus.REJECTED);
            application.setRejectionReason(RejectionReason.CUSTOMER_TOO_OLD);
            loanApplicationRepository.save(application);
        } else {
            application.setStatus(RequestStatus.IN_REVIEW);
            loanApplicationRepository.save(application);
            List<PaymentScheduleItem> schedule = generateSchedule(application);
            paymentScheduleItemRepository.saveAll(schedule);
        }

        return application;
    }

    public List<LoanApplication> list() {
        return loanApplicationRepository.findAll();
    }

    public LoanApplicationDetailResponse getById(UUID id) {
        LoanApplication application = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan application not found"));

        List<PaymentScheduleItemResponse> schedule = paymentScheduleItemRepository
                .findByLoanApplicationOrderByInstallmentNumber(application)
                .stream()
                .map(item -> new PaymentScheduleItemResponse(
                        item.getInstallmentNumber(),
                        item.getPaymentDate(),
                        item.getPaymentAmount(),
                        item.getPrincipalAmount(),
                        item.getInterestAmount(),
                        item.getRemainingBalance()
                )).toList();

        return new LoanApplicationDetailResponse(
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
                application.getCreatedAt(),
                schedule
        );
    }

    public void approve(UUID id){
        LoanApplication application = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan application not found"));
        
        if (application.getStatus() != RequestStatus.IN_REVIEW) {                                                                                                                                            
          throw new IllegalStateException("Only applications in IN_REVIEW status can be approved");                                                                                                        
        }
        
        application.setStatus(RequestStatus.APPROVED);
        loanApplicationRepository.save(application);
        
    }

    public void reject(UUID id, RejectionReason reason){
        LoanApplication application = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan application not found"));
        
        if (application.getStatus() != RequestStatus.IN_REVIEW) {                                                                                                                                            
          throw new IllegalStateException("Only applications in IN_REVIEW status can be rejected");
        }

        application.setStatus(RequestStatus.REJECTED);
        application.setRejectionReason(reason);
        loanApplicationRepository.save(application);
    }

    private List<PaymentScheduleItem> generateSchedule(LoanApplication application) {
        BigDecimal monthlyRate = application.getInterestMargin()
                .add(application.getBaseInterestRate())
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        int n = application.getLoanPeriodMonths();
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusR.pow(n);
        BigDecimal monthlyPayment = application.getLoanAmount()
                .multiply(monthlyRate.multiply(power))
                .divide(power.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);

        List<PaymentScheduleItem> schedule = new ArrayList<>();
        BigDecimal remaining = application.getLoanAmount();
        LocalDate paymentDate = LocalDate.now();

        for (int i = 1; i <= n; i++) {
            BigDecimal interest = remaining.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principal = monthlyPayment.subtract(interest);
            remaining = remaining.subtract(principal);

            PaymentScheduleItem item = new PaymentScheduleItem();
            item.setLoanApplication(application);
            item.setInstallmentNumber(i);
            item.setPaymentDate(paymentDate);
            item.setPaymentAmount(monthlyPayment);
            item.setInterestAmount(interest);
            item.setPrincipalAmount(principal);
            item.setRemainingBalance(remaining.max(BigDecimal.ZERO));
            schedule.add(item);

            paymentDate = paymentDate.plusMonths(1);
        }

        return schedule;
    }
}

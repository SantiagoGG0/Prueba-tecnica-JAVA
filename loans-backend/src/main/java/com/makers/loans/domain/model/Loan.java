package com.makers.loans.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Loan {

    private Long id;
    private BigDecimal amount;
    private Integer termMonths;
    private LoanStatus status;
    private Long userId;
    private LocalDateTime createdAt;

    public Loan() {}

    public Loan(BigDecimal amount, Integer termMonths, Long userId) {
        this.amount = amount;
        this.termMonths = termMonths;
        this.userId = userId;
        this.status = LoanStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }

    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

package com.makers.loans.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class LoanRequest {

    @NotNull
    @DecimalMin(value = "1.0", message = "El monto debe ser mayor a 0")
    private BigDecimal amount;

    @NotNull
    @Min(value = 1, message = "El plazo debe ser al menos 1 mes")
    private Integer termMonths;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }
}

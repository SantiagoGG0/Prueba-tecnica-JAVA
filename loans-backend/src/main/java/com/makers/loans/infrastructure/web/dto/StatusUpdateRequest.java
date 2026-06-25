package com.makers.loans.infrastructure.web.dto;

import com.makers.loans.domain.model.LoanStatus;
import jakarta.validation.constraints.NotNull;

public class StatusUpdateRequest {

    @NotNull
    private LoanStatus status;

    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
}

package com.makers.loans.domain.port.in;

import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.LoanStatus;

import java.math.BigDecimal;
import java.util.List;

public interface LoanService {

    Loan requestLoan(Long userId, BigDecimal amount, Integer termMonths);

    Loan updateStatus(Long loanId, LoanStatus newStatus);

    List<Loan> getLoansForUser(Long userId);

    List<Loan> getAllLoans();

    Loan getLoanById(Long loanId);
}

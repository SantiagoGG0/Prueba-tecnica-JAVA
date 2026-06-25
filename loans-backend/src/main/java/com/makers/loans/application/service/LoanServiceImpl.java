package com.makers.loans.application.service;

import com.makers.loans.domain.exception.LoanNotFoundException;
import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.LoanStatus;
import com.makers.loans.domain.port.in.LoanService;
import com.makers.loans.domain.port.out.LoanRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepo;

    public LoanServiceImpl(LoanRepository loanRepo) {
        this.loanRepo = loanRepo;
    }

    @Override
    @Transactional
    @CacheEvict(value = "loans", allEntries = true)
    public Loan requestLoan(Long userId, BigDecimal amount, Integer termMonths) {
        var loan = new Loan(amount, termMonths, userId);
        return loanRepo.save(loan);
    }

    @Override
    @Transactional
    @CacheEvict(value = "loans", allEntries = true)
    public Loan updateStatus(Long loanId, LoanStatus newStatus) {
        var loan = loanRepo.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Prestamo no encontrado: " + loanId));
        loan.setStatus(newStatus);
        return loanRepo.save(loan);
    }

    @Override
    @Cacheable("loans")
    public List<Loan> getLoansForUser(Long userId) {
        return loanRepo.findByUserId(userId);
    }

    @Override
    @Cacheable("loans")
    public List<Loan> getAllLoans() {
        return loanRepo.findAll();
    }

    @Override
    public Loan getLoanById(Long loanId) {
        return loanRepo.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Prestamo no encontrado: " + loanId));
    }
}

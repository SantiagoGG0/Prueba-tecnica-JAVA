package com.makers.loans.infrastructure.persistence.adapter;

import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.port.out.LoanRepository;
import com.makers.loans.infrastructure.persistence.entity.LoanEntity;
import com.makers.loans.infrastructure.persistence.repository.LoanJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class LoanRepositoryAdapter implements LoanRepository {

    private final LoanJpaRepository jpa;

    public LoanRepositoryAdapter(LoanJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Loan save(Loan loan) {
        return toDomain(jpa.save(toEntity(loan)));
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Loan> findByUserId(Long userId) {
        return jpa.findByUserId(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Loan> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    private LoanEntity toEntity(Loan l) {
        var e = new LoanEntity();
        e.setId(l.getId());
        e.setAmount(l.getAmount());
        e.setTermMonths(l.getTermMonths());
        e.setStatus(l.getStatus());
        e.setUserId(l.getUserId());
        e.setCreatedAt(l.getCreatedAt());
        return e;
    }

    private Loan toDomain(LoanEntity e) {
        var l = new Loan();
        l.setId(e.getId());
        l.setAmount(e.getAmount());
        l.setTermMonths(e.getTermMonths());
        l.setStatus(e.getStatus());
        l.setUserId(e.getUserId());
        l.setCreatedAt(e.getCreatedAt());
        return l;
    }
}

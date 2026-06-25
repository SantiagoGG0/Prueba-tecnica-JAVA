package com.makers.loans.application.service;

import com.makers.loans.domain.exception.LoanNotFoundException;
import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.LoanStatus;
import com.makers.loans.domain.port.out.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanRepository loanRepo;

    @InjectMocks
    private LoanServiceImpl service;

    @Test
    void requestLoan_creaPrestamoEnPendiente() {
        var saved = new Loan(BigDecimal.valueOf(1000), 12, 1L);
        saved.setId(1L);
        when(loanRepo.save(any(Loan.class))).thenReturn(saved);

        var result = service.requestLoan(1L, BigDecimal.valueOf(1000), 12);

        assertEquals(LoanStatus.PENDING, result.getStatus());
        assertEquals(1L, result.getUserId());
        verify(loanRepo).save(any(Loan.class));
    }

    @Test
    void updateStatus_lanzaExcepcionSiPrestamoNoExiste() {
        when(loanRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LoanNotFoundException.class,
                () -> service.updateStatus(99L, LoanStatus.APPROVED));
    }

    @Test
    void updateStatus_actualizaEstadoCorrectamente() {
        var loan = new Loan(BigDecimal.valueOf(500), 6, 1L);
        loan.setId(1L);
        when(loanRepo.findById(1L)).thenReturn(Optional.of(loan));
        when(loanRepo.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.updateStatus(1L, LoanStatus.APPROVED);

        assertEquals(LoanStatus.APPROVED, result.getStatus());
    }

    @Test
    void requestLoan_guardsMontoYPlazoDelDominio() {
        var loan = new Loan(BigDecimal.valueOf(2500), 24, 2L);
        loan.setId(5L);
        when(loanRepo.save(any(Loan.class))).thenReturn(loan);

        var result = service.requestLoan(2L, BigDecimal.valueOf(2500), 24);

        assertEquals(BigDecimal.valueOf(2500), result.getAmount());
        assertEquals(24, result.getTermMonths());
    }
}

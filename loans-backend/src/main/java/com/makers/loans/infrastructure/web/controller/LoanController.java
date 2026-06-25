package com.makers.loans.infrastructure.web.controller;

import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.in.LoanService;
import com.makers.loans.domain.port.out.UserRepository;
import com.makers.loans.infrastructure.web.dto.LoanRequest;
import com.makers.loans.infrastructure.web.dto.LoanResponse;
import com.makers.loans.infrastructure.web.dto.StatusUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final UserRepository userRepo;

    public LoanController(LoanService loanService, UserRepository userRepo) {
        this.loanService = loanService;
        this.userRepo = userRepo;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> create(@Valid @RequestBody LoanRequest req,
                                               @AuthenticationPrincipal UserDetails principal) {
        var user = findUser(principal.getUsername());
        var loan = loanService.requestLoan(user.getId(), req.getAmount(), req.getTermMonths());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(loan));
    }

    @GetMapping
    public ResponseEntity<List<LoanResponse>> list(@AuthenticationPrincipal UserDetails principal) {
        var loans = isAdmin(principal)
                ? loanService.getAllLoans()
                : loanService.getLoansForUser(findUser(principal.getUsername()).getId());
        return ResponseEntity.ok(loans.stream().map(this::toResponse).toList());
    }

    // endpoint reactivo - util para streaming de estado en tiempo real
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<LoanResponse> stream(@AuthenticationPrincipal UserDetails principal) {
        var loans = isAdmin(principal)
                ? loanService.getAllLoans()
                : loanService.getLoansForUser(findUser(principal.getUsername()).getId());
        return Flux.fromIterable(loans).map(this::toResponse);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<LoanResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody StatusUpdateRequest req) {
        var updated = loanService.updateStatus(id, req.getStatus());
        return ResponseEntity.ok(toResponse(updated));
    }

    private User findUser(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    private boolean isAdmin(UserDetails u) {
        return u.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private LoanResponse toResponse(Loan loan) {
        String email = userRepo.findById(loan.getUserId())
                .map(User::getEmail).orElse("unknown");
        var r = new LoanResponse();
        r.setId(loan.getId());
        r.setAmount(loan.getAmount());
        r.setTermMonths(loan.getTermMonths());
        r.setStatus(loan.getStatus());
        r.setUserId(loan.getUserId());
        r.setUserEmail(email);
        r.setCreatedAt(loan.getCreatedAt());
        return r;
    }
}

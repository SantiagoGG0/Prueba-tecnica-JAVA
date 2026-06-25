package com.makers.loans.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.port.in.LoanService;
import com.makers.loans.domain.port.out.UserRepository;
import com.makers.loans.infrastructure.security.JwtFilter;
import com.makers.loans.infrastructure.security.JwtUtil;
import com.makers.loans.infrastructure.security.UserDetailsServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoanController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private LoanService loanService;

    @MockBean
    private UserRepository userRepo;

    @MockBean
    private JwtFilter jwtFilter;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    @WithMockUser(username = "usuario@test.com", roles = {"USER"})
    void getLoans_retornaListaVacia_cuandoNoHayPrestamos() throws Exception {
        var mockUser = new com.makers.loans.domain.model.User(1L, "usuario@test.com", "", "USER");
        when(userRepo.findByEmail("usuario@test.com")).thenReturn(Optional.of(mockUser));
        when(loanService.getLoansForUser(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @WithMockUser(username = "usuario@test.com", roles = {"USER"})
    void getLoans_retornaPrestamoDelUsuario() throws Exception {
        var mockUser = new com.makers.loans.domain.model.User(1L, "usuario@test.com", "", "USER");
        var loan = new Loan(BigDecimal.valueOf(1500), 18, 1L);
        loan.setId(1L);

        when(userRepo.findByEmail("usuario@test.com")).thenReturn(Optional.of(mockUser));
        when(loanService.getLoansForUser(1L)).thenReturn(List.of(loan));
        when(userRepo.findById(1L)).thenReturn(Optional.of(mockUser));

        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value(1500))
                .andExpect(jsonPath("$[0].termMonths").value(18));
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void getLoans_adminVeTodosLosPrestamos() throws Exception {
        var adminUser = new com.makers.loans.domain.model.User(2L, "admin@test.com", "", "ADMIN");
        var loan1 = new Loan(BigDecimal.valueOf(1000), 12, 1L);
        loan1.setId(1L);
        var loan2 = new Loan(BigDecimal.valueOf(3000), 36, 1L);
        loan2.setId(2L);

        when(loanService.getAllLoans()).thenReturn(List.of(loan1, loan2));
        when(userRepo.findById(1L)).thenReturn(Optional.of(
                new com.makers.loans.domain.model.User(1L, "usuario@test.com", "", "USER")));

        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(username = "usuario@test.com", roles = {"USER"})
    void createLoan_retorna201() throws Exception {
        var mockUser = new com.makers.loans.domain.model.User(1L, "usuario@test.com", "", "USER");
        var created = new Loan(BigDecimal.valueOf(2000), 12, 1L);
        created.setId(3L);

        when(userRepo.findByEmail("usuario@test.com")).thenReturn(Optional.of(mockUser));
        when(loanService.requestLoan(1L, BigDecimal.valueOf(2000), 12)).thenReturn(created);
        when(userRepo.findById(1L)).thenReturn(Optional.of(mockUser));

        String body = "{\"amount\": 2000, \"termMonths\": 12}";

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(2000));
    }
}

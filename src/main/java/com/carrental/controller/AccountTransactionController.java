
package com.carrental.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.dto.AccountBalanceResponse;
import com.carrental.dto.AccountTransactionResponse;
import com.carrental.dto.ExpenseTransactionRequest;
import com.carrental.dto.IncomeTransactionRequest;
import com.carrental.entity.TransactionType;
import com.carrental.service.AccountTransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/accounts")
public class AccountTransactionController {

    private final AccountTransactionService accountTransactionService;

    public AccountTransactionController(
            AccountTransactionService accountTransactionService) {

        this.accountTransactionService = accountTransactionService;
    }

    // ADD INCOME
    @PostMapping("/income")
    public ResponseEntity<AccountTransactionResponse> addIncome(
            @Valid @RequestBody IncomeTransactionRequest request) {

        AccountTransactionResponse response =
                accountTransactionService.addIncome(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ADD EXPENSE
    @PostMapping("/expense")
    public ResponseEntity<AccountTransactionResponse> addExpense(
            @Valid @RequestBody ExpenseTransactionRequest request) {

        AccountTransactionResponse response =
                accountTransactionService.addExpense(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET CURRENT ACCOUNT BALANCE
    @GetMapping("/balance")
    public ResponseEntity<AccountBalanceResponse> getCurrentBalance() {

        AccountBalanceResponse response =
                accountTransactionService.getCurrentBalance();

        return ResponseEntity.ok(response);
    }

    // GET ALL TRANSACTIONS WITH FILTERS AND PAGINATION
    @GetMapping("/transactions")
    public ResponseEntity<Page<AccountTransactionResponse>> getTransactions(

            @RequestParam(required = false)
            TransactionType transactionType,

            @RequestParam(required = false)
            LocalDate fromDate,

            @RequestParam(required = false)
            LocalDate toDate,

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        Page<AccountTransactionResponse> transactions =
                accountTransactionService.getTransactions(
                        transactionType,
                        fromDate,
                        toDate,
                        search,
                        page,
                        size
                );

        return ResponseEntity.ok(transactions);
    }
}


package com.carrental.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;

import com.carrental.dto.AccountBalanceResponse;
import com.carrental.dto.AccountTransactionResponse;
import com.carrental.dto.ExpenseTransactionRequest;
import com.carrental.dto.IncomeTransactionRequest;
import com.carrental.entity.TransactionType;

public interface AccountTransactionService {

    AccountTransactionResponse addIncome(
            IncomeTransactionRequest request);

    AccountTransactionResponse addExpense(
            ExpenseTransactionRequest request);

    AccountBalanceResponse getCurrentBalance();

    Page<AccountTransactionResponse> getTransactions(
            TransactionType transactionType,
            LocalDate fromDate,
            LocalDate toDate,
            String search,
            int page,
            int size);
}

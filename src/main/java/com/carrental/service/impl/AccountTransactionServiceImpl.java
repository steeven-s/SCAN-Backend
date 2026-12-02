
package com.carrental.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carrental.dto.AccountBalanceResponse;
import com.carrental.dto.AccountTransactionResponse;
import com.carrental.dto.ExpenseTransactionRequest;
import com.carrental.dto.IncomeTransactionRequest;
import com.carrental.entity.AccountBalance;
import com.carrental.entity.AccountTransaction;
import com.carrental.entity.TransactionType;
import com.carrental.repository.AccountBalanceRepository;
import com.carrental.repository.AccountTransactionRepository;
import com.carrental.service.AccountTransactionService;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.carrental.entity.TransactionType;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.carrental.entity.TransactionType;
@Service
public class AccountTransactionServiceImpl
        implements AccountTransactionService {

    private final AccountTransactionRepository transactionRepository;
    private final AccountBalanceRepository balanceRepository;

    public AccountTransactionServiceImpl(
            AccountTransactionRepository transactionRepository,
            AccountBalanceRepository balanceRepository) {

        this.transactionRepository = transactionRepository;
        this.balanceRepository = balanceRepository;
    }

    // ADD INCOME
    @Override
    @Transactional
    public AccountTransactionResponse addIncome(
            IncomeTransactionRequest request) {

        AccountBalance balance = getLockedAccountBalance();

        BigDecimal previousBalance = balance.getCurrentBalance();
        BigDecimal incomeAmount = request.amount();

        BigDecimal newBalance =
                previousBalance.add(incomeAmount);

        AccountTransaction transaction = new AccountTransaction();

        transaction.setTransactionType(TransactionType.INCOME);
        transaction.setAmount(incomeAmount);
        transaction.setDriverName(null);

        transaction.setDriverAmount(BigDecimal.ZERO);
        transaction.setFuelAmount(BigDecimal.ZERO);
        transaction.setOtherAmount(BigDecimal.ZERO);

        transaction.setTotalExpense(BigDecimal.ZERO);
        transaction.setNetAmount(incomeAmount);

        transaction.setDescription(request.description().trim());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setBalanceAfter(newBalance);

        AccountTransaction savedTransaction =
                transactionRepository.save(transaction);

        balance.setCurrentBalance(newBalance);
        balanceRepository.save(balance);

        return toResponse(savedTransaction);
    }

    // ADD EXPENSE
    @Override
    @Transactional
    public AccountTransactionResponse addExpense(
            ExpenseTransactionRequest request) {

        BigDecimal driverAmount = request.driverAmount();
        BigDecimal fuelAmount = request.fuelAmount();
        BigDecimal otherAmount = request.otherAmount();

        BigDecimal totalExpense = driverAmount
                .add(fuelAmount)
                .add(otherAmount);

        // Expense must contain at least one positive amount
        if (totalExpense.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Expense total must be greater than zero");
        }

        // Driver name is required when driver amount is entered
        if (driverAmount.compareTo(BigDecimal.ZERO) > 0
                && (request.driverName() == null
                || request.driverName().trim().isEmpty())) {

            throw new IllegalArgumentException(
                    "Driver name is required when driver amount is greater than zero");
        }

        AccountBalance balance = getLockedAccountBalance();

        BigDecimal previousBalance = balance.getCurrentBalance();

        BigDecimal netAmount = totalExpense.negate();

        BigDecimal newBalance =
                previousBalance.subtract(totalExpense);

        AccountTransaction transaction = new AccountTransaction();

        transaction.setTransactionType(TransactionType.EXPENSE);
        transaction.setAmount(null);

        String driverName = request.driverName();

        if (driverName != null && !driverName.trim().isEmpty()) {
            driverName = driverName.trim();
        } else {
            driverName = null;
        }

        transaction.setDriverName(driverName);

        transaction.setDriverAmount(driverAmount);
        transaction.setFuelAmount(fuelAmount);
        transaction.setOtherAmount(otherAmount);

        transaction.setTotalExpense(totalExpense);
        transaction.setNetAmount(netAmount);

        transaction.setDescription(request.description().trim());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setBalanceAfter(newBalance);

        AccountTransaction savedTransaction =
                transactionRepository.save(transaction);

        balance.setCurrentBalance(newBalance);
        balanceRepository.save(balance);

        return toResponse(savedTransaction);
    }

    // GET CURRENT ACCOUNT BALANCE
    @Override
    @Transactional(readOnly = true)
    public AccountBalanceResponse getCurrentBalance() {

        AccountBalance balance = balanceRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException(
                        "Account balance record with id 1 not found"));

        return new AccountBalanceResponse(
                balance.getCurrentBalance());
    }

    // LOCK ACCOUNT BALANCE ROW
    private AccountBalance getLockedAccountBalance() {

        return balanceRepository.findByIdForUpdate(1L)
                .orElseThrow(() -> new RuntimeException(
                        "Account balance record with id 1 not found"));
    }

    // ENTITY TO RESPONSE DTO
    private AccountTransactionResponse toResponse(
            AccountTransaction transaction) {

        return new AccountTransactionResponse(
                transaction.getId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getDriverName(),
                transaction.getDriverAmount(),
                transaction.getFuelAmount(),
                transaction.getOtherAmount(),
                transaction.getTotalExpense(),
                transaction.getNetAmount(),
                transaction.getDescription(),
                transaction.getTransactionDate(),
                transaction.getBalanceAfter(),
                transaction.getCreatedAt()
        );
    }
    


@Override
@Transactional(readOnly = true)
public Page<AccountTransactionResponse> getTransactions(
        TransactionType transactionType,
        LocalDate fromDate,
        LocalDate toDate,
        String search,
        int page,
        int size) {

    if (page < 0) {
        throw new IllegalArgumentException(
                "Page number cannot be negative");
    }

    if (size < 1 || size > 100) {
        throw new IllegalArgumentException(
                "Page size must be between 1 and 100");
    }

    if (fromDate != null
            && toDate != null
            && fromDate.isAfter(toDate)) {

        throw new IllegalArgumentException(
                "From date cannot be after to date");
    }

    String normalizedSearch = search;

    if (normalizedSearch != null) {
        normalizedSearch = normalizedSearch.trim();

        if (normalizedSearch.isEmpty()) {
            normalizedSearch = null;
        }
    }

    Specification<AccountTransaction> specification =
            (root, query, criteriaBuilder) ->
                    criteriaBuilder.conjunction();

    // FILTER BY TRANSACTION TYPE
    if (transactionType != null) {
        specification = specification.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(
                                root.get("transactionType"),
                                transactionType
                        )
        );
    }

    // FILTER FROM DATE
    if (fromDate != null) {
        specification = specification.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("transactionDate"),
                                fromDate
                        )
        );
    }

    // FILTER TO DATE
    if (toDate != null) {
        specification = specification.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("transactionDate"),
                                toDate
                        )
        );
    }

    // SEARCH DESCRIPTION OR DRIVER NAME
    if (normalizedSearch != null) {

        String searchPattern =
                "%" + normalizedSearch.toLowerCase() + "%";

        specification = specification.and(
                (root, query, criteriaBuilder) -> {

                    var descriptionPredicate =
                            criteriaBuilder.like(
                                    criteriaBuilder.lower(
                                            root.get("description")
                                    ),
                                    searchPattern
                            );

                    var driverPredicate =
                            criteriaBuilder.like(
                                    criteriaBuilder.lower(
                                            criteriaBuilder.coalesce(
                                                    root.get("driverName"),
                                                    ""
                                            )
                                    ),
                                    searchPattern
                            );

                    return criteriaBuilder.or(
                            descriptionPredicate,
                            driverPredicate
                    );
                }
        );
    }

    Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(
                    Sort.Order.desc("transactionDate"),
                    Sort.Order.desc("id")
            )
    );

    Page<AccountTransaction> transactions =
            transactionRepository.findAll(
                    specification,
                    pageable
            );

    return transactions.map(this::toResponse);
}


}


package com.carrental.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.carrental.entity.TransactionType;

public record AccountTransactionResponse(
        Long id,
        TransactionType transactionType,
        BigDecimal amount,
        String driverName,
        BigDecimal driverAmount,
        BigDecimal fuelAmount,
        BigDecimal otherAmount,
        BigDecimal totalExpense,
        BigDecimal netAmount,
        String description,
        LocalDate transactionDate,
        BigDecimal balanceAfter,
        LocalDateTime createdAt
) {
}

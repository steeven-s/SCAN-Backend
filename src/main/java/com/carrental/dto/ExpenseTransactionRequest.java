
package com.carrental.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseTransactionRequest(

        @Size(max = 150, message = "Driver name cannot exceed 150 characters")
        String driverName,

        @NotNull(message = "Driver amount is required")
        @DecimalMin(value = "0.00", message = "Driver amount cannot be negative")
        BigDecimal driverAmount,

        @NotNull(message = "Fuel amount is required")
        @DecimalMin(value = "0.00", message = "Fuel amount cannot be negative")
        BigDecimal fuelAmount,

        @NotNull(message = "Other amount is required")
        @DecimalMin(value = "0.00", message = "Other amount cannot be negative")
        BigDecimal otherAmount,

        @NotBlank(message = "Description is required")
        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate

) {
}

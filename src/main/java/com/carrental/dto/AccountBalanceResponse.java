
package com.carrental.dto;

import java.math.BigDecimal;

public record AccountBalanceResponse(
        BigDecimal currentBalance
) {
}

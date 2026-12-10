package com.nexopay.nexopay.dto;

import com.nexopay.nexopay.model.Currency;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeResponse {
    private Currency fromCurrency;
    private Currency toCurrency;
    private BigDecimal amountFrom;
    private BigDecimal amountReceived;
    private BigDecimal commission;
    private BigDecimal fromBalanceAfter;
    private BigDecimal toBalanceAfter;
}
package com.nexopay.nexopay.dto;

import com.nexopay.nexopay.model.Currency;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawRequest {

    @NotNull
    private Currency currency;

    @NotNull
    @Positive
    private BigDecimal amount;
}
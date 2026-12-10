package com.nexopay.nexopay.dto;

import com.nexopay.nexopay.model.Currency;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletResponse {
    private Long id;
    private Currency currency;
    private BigDecimal balance;
}
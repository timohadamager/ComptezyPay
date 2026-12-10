package com.nexopay.nexopay.dto;

import com.nexopay.nexopay.model.Currency;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

    @NotBlank
    @Email
    private String receiverEmail;

    @NotNull
    private Currency currency;

    @NotNull
    @Positive
    private BigDecimal amount;
}
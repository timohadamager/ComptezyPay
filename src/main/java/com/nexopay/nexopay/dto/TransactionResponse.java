package com.nexopay.nexopay.dto;

import com.nexopay.nexopay.model.Currency;
import com.nexopay.nexopay.model.TransactionStatus;
import com.nexopay.nexopay.model.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private String senderEmail;
    private String receiverEmail;
    private Currency currency;
    private BigDecimal amount;
    private TransactionType type;
    private TransactionStatus status;
    private LocalDateTime createdAt;
}
package com.nexopay.nexopay.controller;

import com.nexopay.nexopay.dto.*;
import com.nexopay.nexopay.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    private String getCurrentEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    @GetMapping("/wallets/my")
    public List<WalletResponse> myWallets() {
        return walletService.getMyWallets(getCurrentEmail());
    }

    @PostMapping("/wallets/deposit")
    public WalletResponse deposit(@Valid @RequestBody DepositRequest request) {
        return walletService.deposit(getCurrentEmail(), request);
    }

    @PostMapping("/wallets/withdraw")
    public WalletResponse withdraw(@Valid @RequestBody WithdrawRequest request) {
        return walletService.withdraw(getCurrentEmail(), request);
    }

    @PostMapping("/transfers")
    public TransactionResponse transfer(@Valid @RequestBody TransferRequest request) {
        return walletService.transfer(getCurrentEmail(), request);
    }

    @PostMapping("/exchange")
    public ExchangeResponse exchange(@Valid @RequestBody ExchangeRequest request) {
        return walletService.exchange(getCurrentEmail(), request);
    }

    @GetMapping("/transactions/my")
    public List<TransactionResponse> myHistory() {
        return walletService.getMyHistory(getCurrentEmail());
    }
}
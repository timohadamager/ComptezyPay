package com.nexopay.nexopay.service;

import com.nexopay.nexopay.dto.DepositRequest;
import com.nexopay.nexopay.dto.ExchangeRequest;
import com.nexopay.nexopay.dto.ExchangeResponse;
import com.nexopay.nexopay.dto.TransactionResponse;
import com.nexopay.nexopay.dto.TransferRequest;
import com.nexopay.nexopay.dto.WalletResponse;
import com.nexopay.nexopay.dto.WithdrawRequest;
import com.nexopay.nexopay.model.Currency;
import com.nexopay.nexopay.model.Transaction;
import com.nexopay.nexopay.model.TransactionStatus;
import com.nexopay.nexopay.model.TransactionType;
import com.nexopay.nexopay.model.User;
import com.nexopay.nexopay.model.Wallet;
import com.nexopay.nexopay.repository.TransactionRepository;
import com.nexopay.nexopay.repository.UserRepository;
import com.nexopay.nexopay.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WalletService {

    private static final BigDecimal DAILY_LIMIT_RUB = new BigDecimal("100000");

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public List<WalletResponse> getMyWallets(String email) {
        User user = findUser(email);
        return walletRepository.findAllByUser(user).stream()
                .map(this::toWalletResponse)
                .toList();
    }

    @Transactional
    public WalletResponse deposit(String email, DepositRequest request) {
        User user = findUser(email);
        Wallet wallet = walletRepository.findByUserAndCurrency(user, request.getCurrency())
                .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        walletRepository.save(wallet);

        Transaction tx = Transaction.builder()
                .senderUser(null)
                .receiverUser(user)
                .currency(request.getCurrency())
                .amount(request.getAmount())
                .type(TransactionType.DEPOSIT)
                .status(TransactionStatus.COMPLETED)
                .build();
        transactionRepository.save(tx);

        return toWalletResponse(wallet);
    }

    @Transactional
    public WalletResponse withdraw(String email, WithdrawRequest request) {
        User user = findUser(email);

        checkDailyLimit(user, request.getAmount(), request.getCurrency());

        Wallet wallet = walletRepository.findByUserAndCurrency(user, request.getCurrency())
                .orElseThrow(() -> new IllegalArgumentException("Кошелёк не найден"));

        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Недостаточно средств");
        }

        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        walletRepository.save(wallet);

        Transaction tx = Transaction.builder()
                .senderUser(user)
                .receiverUser(null)
                .currency(request.getCurrency())
                .amount(request.getAmount())
                .type(TransactionType.WITHDRAWAL)
                .status(TransactionStatus.COMPLETED)
                .build();
        transactionRepository.save(tx);

        return toWalletResponse(wallet);
    }

    @Transactional
    public TransactionResponse transfer(String senderEmail, TransferRequest request) {
        User sender = findUser(senderEmail);
        User receiver = findUser(request.getReceiverEmail());

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("Нельзя перевести самому себе");
        }

        checkDailyLimit(sender, request.getAmount(), request.getCurrency());

        Wallet senderWallet = walletRepository.findByUserAndCurrency(sender, request.getCurrency())
                .orElseThrow(() -> new IllegalArgumentException("Кошелёк отправителя не найден"));
        Wallet receiverWallet = walletRepository.findByUserAndCurrency(receiver, request.getCurrency())
                .orElseThrow(() -> new IllegalArgumentException("Кошелёк получателя не найден"));

        if (senderWallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Недостаточно средств");
        }

        senderWallet.setBalance(senderWallet.getBalance().subtract(request.getAmount()));
        receiverWallet.setBalance(receiverWallet.getBalance().add(request.getAmount()));
        walletRepository.save(senderWallet);
        walletRepository.save(receiverWallet);

        Transaction tx = Transaction.builder()
                .senderUser(sender)
                .receiverUser(receiver)
                .currency(request.getCurrency())
                .amount(request.getAmount())
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .build();
        tx = transactionRepository.save(tx);

        return toTransactionResponse(tx);
    }

    @Transactional
    public ExchangeResponse exchange(String email, ExchangeRequest request) {
        User user = findUser(email);

        if (request.getFromCurrency() == request.getToCurrency()) {
            throw new IllegalArgumentException("Нельзя обменять валюту на неё же");
        }

        checkDailyLimit(user, request.getAmount(), request.getFromCurrency());

        Wallet fromWallet = walletRepository.findByUserAndCurrency(user, request.getFromCurrency())
                .orElseThrow(() -> new IllegalArgumentException("Кошелёк списания не найден"));
        Wallet toWallet = walletRepository.findByUserAndCurrency(user, request.getToCurrency())
                .orElseThrow(() -> new IllegalArgumentException("Кошелёк зачисления не найден"));

        if (fromWallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Недостаточно средств для обмена");
        }

        BigDecimal rateFrom = rateToRub(request.getFromCurrency());
        BigDecimal rateTo = rateToRub(request.getToCurrency());

        BigDecimal converted = request.getAmount()
                .multiply(rateFrom)
                .divide(rateTo, 2, RoundingMode.HALF_UP);

        BigDecimal commission = converted
                .multiply(new BigDecimal("0.01"))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal received = converted.subtract(commission)
                .setScale(2, RoundingMode.HALF_UP);

        fromWallet.setBalance(fromWallet.getBalance().subtract(request.getAmount()));
        toWallet.setBalance(toWallet.getBalance().add(received));
        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);

        Transaction tx = Transaction.builder()
                .senderUser(user)
                .receiverUser(user)
                .currency(request.getToCurrency())
                .amount(received)
                .type(TransactionType.EXCHANGE)
                .status(TransactionStatus.COMPLETED)
                .build();
        transactionRepository.save(tx);

        return ExchangeResponse.builder()
                .fromCurrency(request.getFromCurrency())
                .toCurrency(request.getToCurrency())
                .amountFrom(request.getAmount())
                .amountReceived(received)
                .commission(commission)
                .fromBalanceAfter(fromWallet.getBalance())
                .toBalanceAfter(toWallet.getBalance())
                .build();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getMyHistory(String email) {
        User user = findUser(email);
        List<Transaction> all = new ArrayList<>();
        all.addAll(transactionRepository.findAllBySenderUserOrderByCreatedAtDesc(user));
        all.addAll(transactionRepository.findAllByReceiverUserOrderByCreatedAtDesc(user));

        Map<Long, Transaction> byId = new LinkedHashMap<>();
        for (Transaction t : all) {
            byId.put(t.getId(), t);
        }
        List<Transaction> unique = new ArrayList<>(byId.values());
        unique.sort(Comparator.comparing(Transaction::getCreatedAt).reversed());
        return unique.stream().map(this::toTransactionResponse).toList();
    }

    private void checkDailyLimit(User sender, BigDecimal amount, Currency currency) {
        BigDecimal amountInRub = amount.multiply(rateToRub(currency));

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        List<Transaction> today = transactionRepository
                .findAllBySenderUserAndCreatedAtGreaterThanEqual(sender, startOfDay);

        BigDecimal spentTodayRub = today.stream()
                .filter(t -> t.getType() != TransactionType.DEPOSIT)
                .map(t -> t.getAmount().multiply(rateToRub(t.getCurrency())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (spentTodayRub.add(amountInRub).compareTo(DAILY_LIMIT_RUB) > 0) {
            throw new IllegalArgumentException(
                    "Превышен дневной лимит: 100 000 ₽ в день. Использовано сегодня: " +
                            spentTodayRub.setScale(2, RoundingMode.HALF_UP) + " ₽");
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + email));
    }

    private BigDecimal rateToRub(Currency currency) {
        return switch (currency) {
            case RUB -> BigDecimal.ONE;
            case USD -> new BigDecimal("90");
            case EUR -> new BigDecimal("98");
        };
    }

    private WalletResponse toWalletResponse(Wallet w) {
        return WalletResponse.builder()
                .id(w.getId())
                .currency(w.getCurrency())
                .balance(w.getBalance())
                .build();
    }

    private TransactionResponse toTransactionResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .senderEmail(t.getSenderUser() != null ? t.getSenderUser().getEmail() : null)
                .receiverEmail(t.getReceiverUser() != null ? t.getReceiverUser().getEmail() : null)
                .currency(t.getCurrency())
                .amount(t.getAmount())
                .type(t.getType())
                .status(t.getStatus())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
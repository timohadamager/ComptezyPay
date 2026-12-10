package com.nexopay.nexopay.service;

import com.nexopay.nexopay.dto.AuthResponse;
import com.nexopay.nexopay.dto.LoginRequest;
import com.nexopay.nexopay.dto.RegisterRequest;
import com.nexopay.nexopay.dto.UserResponse;
import com.nexopay.nexopay.dto.WalletResponse;
import com.nexopay.nexopay.model.Currency;
import com.nexopay.nexopay.model.User;
import com.nexopay.nexopay.model.Wallet;
import com.nexopay.nexopay.repository.UserRepository;
import com.nexopay.nexopay.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .build();

        user = userRepository.save(user);

        for (Currency currency : Currency.values()) {
            Wallet wallet = Wallet.builder()
                    .user(user)
                    .currency(currency)
                    .balance(BigDecimal.ZERO)
                    .build();
            walletRepository.save(wallet);
        }

        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = findByEmail(request.getEmail());

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        String token = jwtService.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .build();
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

    private UserResponse toResponse(User user) {
        List<Wallet> wallets = walletRepository.findAllByUser(user);
        List<WalletResponse> walletResponses = wallets.stream()
                .map(w -> WalletResponse.builder()
                        .id(w.getId())
                        .currency(w.getCurrency())
                        .balance(w.getBalance())
                        .build())
                .toList();

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .wallets(walletResponses)
                .build();
    }
}
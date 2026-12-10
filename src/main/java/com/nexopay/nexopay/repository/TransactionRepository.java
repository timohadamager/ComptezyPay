package com.nexopay.nexopay.repository;

import com.nexopay.nexopay.model.Transaction;
import com.nexopay.nexopay.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findAllBySenderUserOrderByCreatedAtDesc(User senderUser);
    List<Transaction> findAllByReceiverUserOrderByCreatedAtDesc(User receiverUser);

    // операции отправителя начиная с указанной даты - для проверки дневного лимита
    List<Transaction> findAllBySenderUserAndCreatedAtGreaterThanEqual(User senderUser, LocalDateTime createdAt);
}
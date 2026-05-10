package com.example.personal_finance.repository;

import com.example.personal_finance.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByIdAndUser_Id(Long id, Long userId);

    List<Transaction> findByUser_IdOrderByCreatedAtDesc(Long userId);
}

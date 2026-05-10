package com.example.personal_finance.service;

import com.example.personal_finance.model.Transaction;
import com.example.personal_finance.model.User;
import com.example.personal_finance.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction saveUserTransaction(Transaction transaction, User user) {
        transaction.setUser(user);

        return this.transactionRepository.save(transaction);
    }


}

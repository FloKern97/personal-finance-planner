package com.example.personal_finance.controller;

import com.example.personal_finance.model.Transaction;
import com.example.personal_finance.model.User;
import com.example.personal_finance.repository.TransactionRepository;
import com.example.personal_finance.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/private/transaction")
public class TransactionController {
    private final TransactionRepository transactionRepository;


    public TransactionController(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveUserTransaction(@RequestBody Transaction transaction) {
        if (transaction.getAmount() == null || transaction.getAmount() <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Betrag muss groesser als 0 sein"));
        }

        if (transaction.getTransactionType() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Transaktionstyp ist erforderlich"));
        }

        User user = SecurityUtils.getCurrentUser();
        transaction.setUser(user);

        if (transaction.getCreatedAt() == null) {
            transaction.setCreatedAt(new Date());
        }

        Transaction savedTransaction = this.transactionRepository.save(transaction);

        return ResponseEntity.status(HttpStatus.CREATED).body(TransactionResponse.from(savedTransaction));
    }

    @GetMapping()
    public ResponseEntity<List<TransactionResponse>> getTransactions() {
        User user = SecurityUtils.getCurrentUser();
        List<TransactionResponse> transactions = this.transactionRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(TransactionResponse::from)
                .toList();

        return ResponseEntity.status(HttpStatus.OK).body(transactions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable Long id) {
        User user = SecurityUtils.getCurrentUser();
        Optional<Transaction> transaction = this.transactionRepository.findByIdAndUser_Id(id, user.getId());

        if (transaction.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(TransactionResponse.from(transaction.get()));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    private record TransactionResponse(Long id, Double amount, String description, Date createdAt, String transactionType) {
        private static TransactionResponse from(Transaction transaction) {
            return new TransactionResponse(
                    transaction.getId(),
                    transaction.getAmount(),
                    transaction.getDescription(),
                    transaction.getCreatedAt(),
                    transaction.getTransactionType() == null ? null : transaction.getTransactionType().name()
            );
        }
    }

    private record ErrorResponse(String message) {}
}

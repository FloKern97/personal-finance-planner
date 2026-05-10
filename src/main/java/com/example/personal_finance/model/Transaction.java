package com.example.personal_finance.model;

import jakarta.persistence.*;

import java.util.Date;
import com.example.personal_finance.enums.TransactionType;

@Entity
@Table(name = "transactions")
public class Transaction {
    public Transaction() {}

    public Transaction(Double amount, String description, Date createdAt, User user) {
        this.amount = amount;
        this.description = description;
        this.createdAt = createdAt;
        this.user = user;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Double amount;

    @Column(nullable = true)
    private String description;

    @Column
    private Date createdAt;

    @Column
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @ManyToOne
    private User user;

    public Long getId() {
        return id;
    }

    public Transaction setId(Long id) {
        this.id = id;

        return this;
    }

    public Double getAmount() {
        return amount;
    }

    public Transaction setAmount(Double amount) {
        this.amount = amount;

        return this;
    }

    public String getDescription() {
        return description;
    }

    public Transaction setDescription(String description) {
        this.description = description;

        return this;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Transaction setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;

        return this;
    }

    public TransactionType getTransactionType() {
        return this.transactionType;
    }

    public Transaction setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;

        return this;
    }

    public User getUser() {
        return user;
    }

    public Transaction setUser(User user) {
        this.user = user;

        return this;
    }
}

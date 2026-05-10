package com.example.personal_finance.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    @Column
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @OneToMany
    List<Transaction> transactions;

    public User() {}

    public User(String email, String password) {
        this.email = email;
        this.password = password;

        this.transactions = new ArrayList<Transaction>();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public User setEmail(String email) {
        this.email = email;

        return this;
    }

    public String getPassword() {
        return password;
    }

    public User setPassword(String password) {
        this.password = password;

        return this;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public List<Transaction> addTransaction(Transaction transaction) {
        if (!this.transactions.contains(transaction)) {
            this.transactions.add(transaction);
        }

        return this.transactions;
    }

    public boolean removeTransaction(Transaction transaction) {
        return this.transactions.remove(transaction);
    }
}

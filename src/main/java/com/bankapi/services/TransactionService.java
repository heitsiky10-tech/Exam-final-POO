package com.bankapi.services;

import com.bankapi.models.Transaction;
import com.bankapi.models.TransactionType;
import com.bankapi.repositories.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Optional<Transaction> getTransactionById(String id) {
        return transactionRepository.findById(id);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }


    public List<Transaction> getTransactionsByType(TransactionType type) {
        return transactionRepository.findAllByType(type);
    }


    public List<Transaction> createTransactions(List<Transaction> transactions) {
        transactions.forEach(t -> {
            if (t.getId() == null || t.getId().isBlank()) {
                t.setId(UUID.randomUUID().toString());
            }
            if (t.getCreatedAt() == null) {
                t.setCreatedAt(Instant.now());
            }
            transactionRepository.save(t);
        });
        return transactions;
    }
}

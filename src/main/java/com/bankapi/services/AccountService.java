package com.bankapi.services;

import com.bankapi.models.Account;
import com.bankapi.models.BalanceResponse;
import com.bankapi.models.Transaction;
import com.bankapi.models.TransactionType;
import com.bankapi.repositories.AccountRepository;
import com.bankapi.repositories.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Optional<Account> getAccountById(String id) {
        return accountRepository.findById(id);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account createOrUpdateAccount(Account account) {
        return accountRepository.save(account);
    }

    public void deleteAccount(String id) {
        accountRepository.deleteById(id);
    }


    public List<Transaction> getTransactionsForAccount(String idAccount) {
        return transactionRepository.findByAccountId(idAccount);
    }


    public BalanceResponse getBalance(String idAccount) {
        List<Transaction> transactions = transactionRepository.findByAccountId(idAccount);

        BigDecimal totalIn = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.IN)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalOut = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.OUT)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalIn.subtract(totalOut);

        return new BalanceResponse(idAccount, balance);
    }
}

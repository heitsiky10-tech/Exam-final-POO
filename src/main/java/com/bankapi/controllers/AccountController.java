package com.bankapi.controllers;

import com.bankapi.models.Account;
import com.bankapi.models.BalanceResponse;
import com.bankapi.models.Transaction;
import com.bankapi.services.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    @GetMapping("/{id}/transactions")
    public ResponseEntity<?> getTransactionsForAccount(@PathVariable String id) {
        Optional<Account> account = accountService.getAccountById(id);
        if (account.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Compte introuvable pour id=" + id);
        }

        List<Transaction> transactions = accountService.getTransactionsForAccount(id);
        return ResponseEntity.ok(transactions);
    }


    @GetMapping("/{id}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String id) {
        Optional<Account> account = accountService.getAccountById(id);
        if (account.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Compte introuvable pour id=" + id);
        }

        BalanceResponse balance = accountService.getBalance(id);
        return ResponseEntity.ok(balance);
    }
}

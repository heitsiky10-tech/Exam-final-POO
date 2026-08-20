package com.bankapi.controllers;

import com.bankapi.models.Account;
import com.bankapi.models.Transaction;
import com.bankapi.models.TransactionType;
import com.bankapi.services.AccountService;
import com.bankapi.services.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;

    public TransactionController(TransactionService transactionService, AccountService accountService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
    }

    /**
     * GET /transactions?type=in|out
     * Si "type" est absent, retourne toutes les transactions ; sinon filtre sur IN ou OUT.
     */
    @GetMapping
    public ResponseEntity<?> getTransactions(@RequestParam(required = false) String type) {
        if (type == null || type.isBlank()) {
            return ResponseEntity.ok(transactionService.getAllTransactions());
        }

        TransactionType transactionType;
        try {
            transactionType = TransactionType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Paramètre 'type' invalide : " + type + " (valeurs attendues : in, out)");
        }

        return ResponseEntity.ok(transactionService.getTransactionsByType(transactionType));
    }


    @PostMapping
    public ResponseEntity<?> createTransactions(@RequestBody List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("La liste de transactions ne peut pas être vide");
        }

        for (Transaction t : transactions) {
            if (t.getIdAccount() == null || t.getIdAccount().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Chaque transaction doit contenir un idAccount");
            }
            Account account = accountService.getAccountById(t.getIdAccount()).orElse(null);
            if (account == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Compte introuvable pour idAccount=" + t.getIdAccount());
            }
        }

        List<Transaction> created = transactionService.createTransactions(transactions);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}

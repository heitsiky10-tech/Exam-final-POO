package com.bankapi.repositories;

import com.bankapi.config.DatabaseConnection;
import com.bankapi.models.Account;
import com.bankapi.models.AccountType;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class AccountRepository {

    private final DatabaseConnection databaseConnection;

    public AccountRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public Optional<Account> findById(String id) {
        String sql = """
                SELECT id, account_type
                FROM account
                WHERE id = ?
                """;
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du compte id=" + id, e);
        }
    }

    public List<Account> findAll() {
        String sql = """
                SELECT id, account_type
                FROM account
                """;
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                accounts.add(mapRow(rs));
            }
            return accounts;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des comptes", e);
        }
    }

    public Account save(Account account) {
        String sql = """
                INSERT INTO account (id, account_type)
                VALUES (?, ?)
                ON CONFLICT (id) DO UPDATE
                SET account_type = EXCLUDED.account_type
                """;
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getId());
            ps.setString(2, account.getAccountType().name());
            ps.executeUpdate();
            return account;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement du compte id=" + account.getId(), e);
        }
    }

    public void deleteById(String id) {
        String sql = """
                DELETE FROM account
                WHERE id = ?
                """;
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du compte id=" + id, e);
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getString("id"),
                AccountType.valueOf(rs.getString("account_type"))
        );
    }
}

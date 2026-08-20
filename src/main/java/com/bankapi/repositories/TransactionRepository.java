package com.bankapi.repositories;

import com.bankapi.config.DatabaseConnection;
import com.bankapi.models.Transaction;
import com.bankapi.models.TransactionType;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TransactionRepository {

    private final DatabaseConnection databaseConnection;

    public TransactionRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public Optional<Transaction> findById(String id) {
        String sql = """
                SELECT id, created_at, transaction_type, amount, reason, id_account
                FROM transaction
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
            throw new RuntimeException("Erreur lors de la recherche de la transaction id=" + id, e);
        }
    }

    public List<Transaction> findAll() {
        String sql = """
                SELECT id, created_at, transaction_type, amount, reason, id_account
                FROM transaction
                ORDER BY created_at DESC
                """;
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des transactions", e);
        }
    }

    /**
     * Retourne les transactions filtrées par type (IN ou OUT).
     * Le filtre brut est appliqué ici via SQL ; les agrégations/calculs métier
     * restent dans la couche service.
     */
    public List<Transaction> findAllByType(TransactionType type) {
        String sql = """
                SELECT id, created_at, transaction_type, amount, reason, id_account
                FROM transaction
                WHERE transaction_type = ?
                ORDER BY created_at DESC
                """;
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des transactions de type=" + type, e);
        }
    }

    public List<Transaction> findByAccountId(String idAccount) {
        String sql = """
                SELECT id, created_at, transaction_type, amount, reason, id_account
                FROM transaction
                WHERE id_account = ?
                ORDER BY created_at DESC
                """;
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idAccount);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des transactions du compte id=" + idAccount, e);
        }
    }

    public Transaction save(Transaction transaction) {
        String sql = """
                INSERT INTO transaction (id, created_at, transaction_type, amount, reason, id_account)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET created_at = EXCLUDED.created_at,
                    transaction_type = EXCLUDED.transaction_type,
                    amount = EXCLUDED.amount,
                    reason = EXCLUDED.reason,
                    id_account = EXCLUDED.id_account
                """;
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transaction.getId());
            ps.setTimestamp(2, Timestamp.from(transaction.getCreatedAt()));
            ps.setString(3, transaction.getTransactionType().name());
            ps.setBigDecimal(4, transaction.getAmount());
            ps.setString(5, transaction.getReason());
            ps.setString(6, transaction.getIdAccount());
            ps.executeUpdate();
            return transaction;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement de la transaction id=" + transaction.getId(), e);
        }
    }

    public void deleteById(String id) {
        String sql = """
                DELETE FROM transaction
                WHERE id = ?
                """;
        try (Connection conn = databaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de la transaction id=" + id, e);
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getString("id"),
                rs.getTimestamp("created_at").toInstant(),
                TransactionType.valueOf(rs.getString("transaction_type")),
                rs.getBigDecimal("amount"),
                rs.getString("reason"),
                rs.getString("id_account")
        );
    }
}

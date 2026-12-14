
package com.bank.banking_system.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final JdbcTemplate jdbcTemplate;

    // Connects report queries to the configured database.
    public ReportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Report 1: Top 10 accounts by transaction volume
    public List<Map<String, Object>> getTopAccounts() {
        String sql = """
            SELECT c.full_name AS customer_name,
                   a.account_number, a.account_type,
                   totals.transaction_volume,
                   totals.total_transaction_amount
            FROM (
                SELECT account_id,
                       COUNT(*) AS transaction_volume,
                       COALESCE(SUM(amount), 0) AS total_transaction_amount
                FROM (
                    SELECT source_account_id AS account_id, amount
                    FROM transactions
                    WHERE source_account_id IS NOT NULL
                    UNION ALL
                    SELECT destination_account_id AS account_id, amount
                    FROM transactions
                    WHERE destination_account_id IS NOT NULL
                ) account_transactions
                GROUP BY account_id
                ORDER BY transaction_volume DESC
                LIMIT 10
            ) totals
            JOIN accounts a ON a.account_id = totals.account_id
            JOIN customers c ON c.customer_id = a.customer_id
            ORDER BY totals.transaction_volume DESC
            LIMIT 10
            """;

        return jdbcTemplate.queryForList(sql);
    }

    // Report 2: Failed transactions grouped by reason
    public List<Map<String, Object>> getFailedTransactions() {
        String sql = """
            SELECT failure_category, failure_reason,
                   COUNT(*) AS total_failed_transactions
            FROM failed_transactions
            GROUP BY failure_category, failure_reason
            ORDER BY total_failed_transactions DESC
            """;

        return jdbcTemplate.queryForList(sql);
    }

    // Report 3: Daily transaction amount by type
    public List<Map<String, Object>> getDailyTransactionReport() {
        String sql = """
            SELECT DATE(created_at) AS transaction_date,
                   transaction_type,
                   COUNT(*) AS total_transactions,
                   SUM(amount) AS total_amount
            FROM transactions
            WHERE status = 'SUCCESS'
            GROUP BY DATE(created_at), transaction_type
            ORDER BY transaction_date DESC, transaction_type
            """;

        return jdbcTemplate.queryForList(sql);
    }

    // Report 4: Accounts with more than N transactions
    public List<Map<String, Object>> getAccountsAboveTransactionLimit(
            int minimumTransactions) {

        if (minimumTransactions < 0) {
            throw new IllegalArgumentException(
                    "Minimum transactions cannot be negative");
        }

        String sql = """
            SELECT c.full_name AS customer_name,
                   a.account_number, a.account_type,
                   totals.transaction_count
            FROM (
                SELECT account_id, COUNT(*) AS transaction_count
                FROM (
                    SELECT source_account_id AS account_id
                    FROM transactions
                    WHERE source_account_id IS NOT NULL
                    UNION ALL
                    SELECT destination_account_id AS account_id
                    FROM transactions
                    WHERE destination_account_id IS NOT NULL
                ) account_transactions
                GROUP BY account_id
                HAVING COUNT(*) > ?
            ) totals
            JOIN accounts a ON a.account_id = totals.account_id
            JOIN customers c ON c.customer_id = a.customer_id
            ORDER BY totals.transaction_count DESC
            """;

        return jdbcTemplate.queryForList(sql, minimumTransactions);
    }

    // Report 5: Complete transaction history for a customer
    public List<Map<String, Object>> getCustomerTransactionHistory(
            Long customerId) {

        String sql = """
            SELECT c.full_name,
                   t.transaction_id, t.transaction_type,
                   t.amount, t.status, t.failure_reason,
                   source_customer.full_name AS source_customer_name,
                   source.account_number AS source_account,
                   destination_customer.full_name AS destination_customer_name,
                   destination.account_number AS destination_account,
                   t.created_at, t.processed_at
            FROM customers c
            JOIN transactions t ON EXISTS (
                SELECT 1 FROM accounts a
                WHERE a.customer_id = c.customer_id
                AND (a.account_id = t.source_account_id
                     OR a.account_id = t.destination_account_id)
            )
            LEFT JOIN accounts source
                ON t.source_account_id = source.account_id
            LEFT JOIN accounts destination
                ON t.destination_account_id = destination.account_id
            LEFT JOIN customers source_customer
                ON source.customer_id = source_customer.customer_id
            LEFT JOIN customers destination_customer
                ON destination.customer_id = destination_customer.customer_id
            WHERE c.customer_id = ?
            ORDER BY t.created_at DESC
            """;

        return jdbcTemplate.queryForList(sql, customerId);
    }
}

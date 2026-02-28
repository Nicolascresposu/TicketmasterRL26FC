package edu.upb.tickmaster.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class PurchaseRepository {
    private final Database database;

    public PurchaseRepository(Database database) {
        this.database = database;
    }

    public void ensureTableExists() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS purchases (
                    id BIGSERIAL PRIMARY KEY,
                    ticket_amount INTEGER NOT NULL CHECK (ticket_amount > 0),
                    client_name VARCHAR(255) NOT NULL,
                    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
                )
                """;

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }

    public long insertPurchase(int ticketAmount, String clientName) throws SQLException {
        String sql = """
                INSERT INTO purchases (ticket_amount, client_name)
                VALUES (?, ?)
                RETURNING id
                """;

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ticketAmount);
            statement.setString(2, clientName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Failed to persist purchase: no id returned.");
                }
                return resultSet.getLong("id");
            }
        }
    }
}

package by.bseu.pp.lab08;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class JdbcMovementRepository implements MovementRepository {
    private Movement mapRow(ResultSet rs) throws SQLException {
        return new Movement(rs.getLong("id"), rs.getString("operation_code"), rs.getLong("source_id"),
                rs.getLong("target_id"), rs.getInt("quantity"));
    }

    /** TODO 5. INSERT через параметры и RETURN_GENERATED_KEYS. Ошибки SQL передавать наружу. */
    @Override
    public Movement insert(Connection connection, String code, long sourceId, long targetId, int quantity)
            throws SQLException {
        Checks.connection(connection);
        Checks.transfer(sourceId, targetId, quantity, code);
        String sql = "INSERT INTO movements (operation_code, source_id, target_id, quantity) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, code);
            statement.setLong(2, sourceId);
            statement.setLong(3, targetId);
            statement.setInt(4, quantity);

            int rows = statement.executeUpdate();
            if (rows != 1) {
                throw new SQLException("Не удалось добавить запись перемещения");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("БД не вернула сгенерированный id перемещения");
                }
                long id = keys.getLong(1);
                return new Movement(id, code, sourceId, targetId, quantity);
            }
        }
    }

    /** TODO 6. Все записи по id по возрастанию, через готовый mapRow. */
    @Override
    public List<Movement> findAll(Connection connection) throws SQLException {
        Checks.connection(connection);
        String sql = "SELECT id, operation_code, source_id, target_id, quantity FROM movements ORDER BY id";
        List<Movement> result = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }
}

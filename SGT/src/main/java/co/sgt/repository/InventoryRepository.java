package co.sgt.repository;

import co.sgt.model.Movement;
import co.sgt.model.MovementType;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class InventoryRepository {
    public void insert(Connection c, long productId, long userId, MovementType type,
                       int quantity, String note, String createdAt) throws SQLException {
        Sql.insert(c, "INSERT INTO inventory_movements(product_id,user_id,type,quantity,note,created_at) "
                + "VALUES (?,?,?,?,?,?)", productId, userId, type.name(), quantity, note, createdAt);
    }

    public List<Movement> latest(Connection c) throws SQLException {
        return Sql.list(c, rs -> new Movement(rs.getString("created_at"), rs.getString("product"),
                        MovementType.valueOf(rs.getString("type")), rs.getInt("quantity"),
                        rs.getString("note"), rs.getString("seller")),
                "SELECT m.*, p.name AS product, u.username AS seller FROM inventory_movements m "
                        + "JOIN products p ON p.id = m.product_id JOIN users u ON u.id = m.user_id "
                        + "ORDER BY m.id DESC LIMIT 500");
    }
}

package co.sgt.repository;

import co.sgt.model.DaySummary;
import co.sgt.model.Sale;
import co.sgt.model.SaleLine;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class SaleRepository {
    public long insert(Connection c, long userId, String createdAt, long total) throws SQLException {
        return Sql.insert(c, "INSERT INTO sales(user_id, created_at, total) VALUES (?,?,?)",
                userId, createdAt, total);
    }

    public void insertLine(Connection c, long saleId, long productId, SaleLine line) throws SQLException {
        Sql.insert(c, "INSERT INTO sale_details(sale_id,product_id,product_name,quantity,unit_price) "
                        + "VALUES (?,?,?,?,?)", saleId, productId, line.productName(),
                line.quantity(), line.unitPrice());
    }

    /** sellerId = null devuelve las ventas de todos. */
    public List<Sale> latest(Connection c, Long sellerId, int limit) throws SQLException {
        return Sql.list(c, rs -> new Sale(rs.getLong("id"), rs.getString("created_at"),
                        rs.getString("username"), rs.getLong("total")),
                "SELECT s.*, u.username FROM sales s JOIN users u ON u.id = s.user_id "
                        + "WHERE ? IS NULL OR s.user_id = ? ORDER BY s.id DESC LIMIT ?",
                sellerId, sellerId, limit);
    }

    public List<SaleLine> lines(Connection c, long saleId, Long sellerId) throws SQLException {
        return Sql.list(c, rs -> new SaleLine(rs.getString("product_name"), rs.getInt("quantity"),
                        rs.getLong("unit_price")),
                "SELECT d.* FROM sale_details d JOIN sales s ON s.id = d.sale_id "
                        + "WHERE d.sale_id = ? AND (? IS NULL OR s.user_id = ?) ORDER BY d.id",
                saleId, sellerId, sellerId);
    }

    public DaySummary summary(Connection c, String day, Long sellerId) throws SQLException {
        return Sql.list(c, rs -> new DaySummary(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getLong(4)),
                "SELECT (SELECT COUNT(*) FROM products WHERE active = 1), "
                        + "(SELECT COUNT(*) FROM products WHERE active = 1 AND stock <= min_stock), "
                        + "COUNT(*), COALESCE(SUM(total), 0) FROM sales "
                        + "WHERE substr(created_at, 1, 10) = ? AND (? IS NULL OR user_id = ?)",
                day, sellerId, sellerId).get(0);
    }
}

package co.sgt.repository;

import co.sgt.model.Product;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class ProductRepository {
    private static final String SELECT =
            "SELECT p.*, c.name AS category FROM products p JOIN categories c ON c.id = p.category_id ";

    private static Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getLong("id"), rs.getString("code"), rs.getString("name"),
                rs.getString("category"), rs.getLong("purchase_price"), rs.getLong("sale_price"),
                rs.getInt("stock"), rs.getInt("min_stock"));
    }

    public List<Product> search(Connection c, String text) throws SQLException {
        // instr evita que % o _ actúen como comodines
        return Sql.list(c, ProductRepository::map, SELECT
                + "WHERE p.active = 1 AND (instr(lower(p.name), lower(?)) > 0 "
                + "OR instr(lower(p.code), lower(?)) > 0) ORDER BY p.name", text, text);
    }

    public Optional<Product> findActive(Connection c, long id) throws SQLException {
        return Sql.list(c, ProductRepository::map, SELECT + "WHERE p.active = 1 AND p.id = ?", id)
                .stream().findFirst();
    }

    public boolean codeTaken(Connection c, String code, long exceptId) throws SQLException {
        return !Sql.list(c, rs -> 1, "SELECT 1 FROM products WHERE code = ? AND id <> ?", code, exceptId)
                .isEmpty();
    }

    public List<String> categories(Connection c) throws SQLException {
        return Sql.list(c, rs -> rs.getString(1), "SELECT name FROM categories ORDER BY name");
    }

    private long categoryId(Connection c, String name) throws SQLException {
        Sql.update(c, "INSERT OR IGNORE INTO categories(name) VALUES (?)", name);
        return Sql.list(c, rs -> rs.getLong(1), "SELECT id FROM categories WHERE name = ?", name).get(0);
    }

    /** El stock inicia en 0: solo cambia mediante movimientos o ventas. */
    public long insert(Connection c, Product p) throws SQLException {
        return Sql.insert(c, "INSERT INTO products(code,name,category_id,purchase_price,sale_price,min_stock) "
                + "VALUES (?,?,?,?,?,?)", p.code(), p.name(), categoryId(c, p.category()),
                p.purchasePrice(), p.salePrice(), p.minStock());
    }

    public void update(Connection c, Product p) throws SQLException {
        Sql.update(c, "UPDATE products SET code=?, name=?, category_id=?, purchase_price=?, sale_price=?, "
                + "min_stock=? WHERE id=?", p.code(), p.name(), categoryId(c, p.category()),
                p.purchasePrice(), p.salePrice(), p.minStock(), p.id());
    }

    public boolean hasHistory(Connection c, long id) throws SQLException {
        return !Sql.list(c, rs -> 1, "SELECT 1 FROM inventory_movements WHERE product_id = ? "
                + "UNION SELECT 1 FROM sale_details WHERE product_id = ?", id, id).isEmpty();
    }

    public void delete(Connection c, long id) throws SQLException {
        Sql.update(c, "DELETE FROM products WHERE id = ?", id);
    }

    public void archive(Connection c, long id) throws SQLException {
        Sql.update(c, "UPDATE products SET active = 0 WHERE id = ?", id);
    }

    /** Devuelve false si el cambio dejaría existencias negativas. */
    public boolean changeStock(Connection c, long id, int delta) throws SQLException {
        return Sql.update(c, "UPDATE products SET stock = stock + ? "
                + "WHERE id = ? AND active = 1 AND stock + ? >= 0", delta, id, delta) == 1;
    }
}

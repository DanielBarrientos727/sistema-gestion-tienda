package co.sgt.service;

import co.sgt.config.Database;
import co.sgt.model.MovementType;
import co.sgt.model.Product;
import co.sgt.repository.InventoryRepository;
import co.sgt.repository.ProductRepository;
import java.util.List;

public final class ProductService {
    private final Database db;
    private final Session session;
    private final ProductRepository products = new ProductRepository();
    private final InventoryRepository inventory = new InventoryRepository();

    public ProductService(Database db, Session session) {
        this.db = db;
        this.session = session;
    }

    public List<Product> search(String text) {
        session.require();
        return db.query(c -> products.search(c, text == null ? "" : text.trim()));
    }

    public List<String> categories() {
        session.require();
        return db.query(products::categories);
    }

    /** id = 0 crea el producto; initialStock solo aplica al crear. */
    public void save(Product input, int initialStock) {
        var admin = session.requireAdmin();
        if (input.code().isBlank() || input.name().isBlank() || input.category().isBlank()) {
            throw new AppException("Código, nombre y categoría son obligatorios.");
        }
        if (input.salePrice() <= 0 || input.purchasePrice() < 0 || input.minStock() < 0 || initialStock < 0) {
            throw new AppException("El precio de venta debe ser mayor que cero y nada puede ser negativo.");
        }
        Product p = new Product(input.id(), input.code().trim(), input.name().trim(), input.category().trim(),
                input.purchasePrice(), input.salePrice(), 0, input.minStock());
        db.transaction(c -> {
            if (products.codeTaken(c, p.code(), p.id())) {
                throw new AppException("Ese código ya está en uso (puede ser de un producto retirado).");
            }
            if (p.id() != 0) {
                products.update(c, p);
                return null;
            }
            long id = products.insert(c, p);
            if (initialStock > 0) {
                products.changeStock(c, id, initialStock);
                inventory.insert(c, id, admin.id(), MovementType.ENTRADA, initialStock,
                        "Existencia inicial", Clock.now());
            }
            return null;
        });
    }

    /** Borra si no tiene historial; si lo tiene, lo retira del catálogo sin perder registros. */
    public void delete(long id) {
        session.requireAdmin();
        db.transaction(c -> {
            if (products.hasHistory(c, id)) {
                products.archive(c, id);
            } else {
                products.delete(c, id);
            }
            return null;
        });
    }
}

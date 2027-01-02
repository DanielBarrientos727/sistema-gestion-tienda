package co.sgt.service;

import co.sgt.config.Database;
import co.sgt.model.Movement;
import co.sgt.model.MovementType;
import co.sgt.repository.InventoryRepository;
import co.sgt.repository.ProductRepository;
import java.util.List;

public final class InventoryService {
    private final Database db;
    private final Session session;
    private final ProductRepository products = new ProductRepository();
    private final InventoryRepository inventory = new InventoryRepository();

    public InventoryService(Database db, Session session) {
        this.db = db;
        this.session = session;
    }

    public void register(long productId, MovementType type, int quantity, String note) {
        var admin = session.requireAdmin();
        if (type == MovementType.VENTA) {
            throw new AppException("Las ventas se registran desde el punto de venta.");
        }
        if (quantity <= 0) {
            throw new AppException("La cantidad debe ser mayor que cero.");
        }
        if (note.isBlank()) {
            throw new AppException("Escribe el motivo del movimiento.");
        }
        db.transaction(c -> {
            int delta = type == MovementType.ENTRADA ? quantity : -quantity;
            if (!products.changeStock(c, productId, delta)) {
                throw new AppException("No hay existencias suficientes o el producto fue retirado.");
            }
            inventory.insert(c, productId, admin.id(), type, quantity, note.trim(), Clock.now());
            return null;
        });
    }

    public List<Movement> history() {
        session.require();
        return db.query(inventory::latest);
    }
}

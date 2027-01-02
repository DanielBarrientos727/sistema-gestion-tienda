package co.sgt.service;

import co.sgt.config.Database;
import co.sgt.model.CartItem;
import co.sgt.model.DaySummary;
import co.sgt.model.MovementType;
import co.sgt.model.Product;
import co.sgt.model.Sale;
import co.sgt.model.SaleLine;
import co.sgt.repository.InventoryRepository;
import co.sgt.repository.ProductRepository;
import co.sgt.repository.SaleRepository;
import java.util.ArrayList;
import java.util.List;

public final class SaleService {
    private final Database db;
    private final Session session;
    private final ProductRepository products = new ProductRepository();
    private final InventoryRepository inventory = new InventoryRepository();
    private final SaleRepository sales = new SaleRepository();

    public SaleService(Database db, Session session) {
        this.db = db;
        this.session = session;
    }

    /**
     * Venta, detalle, stock y movimientos en una sola transacción.
     * Si un precio cambió desde que se armó el carrito, se rechaza para no cobrar distinto a lo mostrado.
     */
    public long register(List<CartItem> cart) {
        var seller = session.require();
        if (cart.isEmpty()) {
            throw new AppException("El carrito está vacío.");
        }
        return db.transaction(c -> {
            List<SaleLine> lines = new ArrayList<>();
            long total = 0;
            for (CartItem item : cart) {
                Product current = products.findActive(c, item.product().id())
                        .orElseThrow(() -> new AppException(item.product().name() + " ya no está disponible."));
                if (current.salePrice() != item.product().salePrice()) {
                    throw new AppException("Cambió el precio de " + current.name() + ". Quítalo y agrégalo de nuevo.");
                }
                if (item.quantity() <= 0) {
                    throw new AppException("Las cantidades deben ser mayores que cero.");
                }
                lines.add(new SaleLine(current.name(), item.quantity(), current.salePrice()));
                total += item.subtotal();
            }
            String now = Clock.now();
            long saleId = sales.insert(c, seller.id(), now, total);
            for (int i = 0; i < cart.size(); i++) {
                CartItem item = cart.get(i);
                long productId = item.product().id();
                if (!products.changeStock(c, productId, -item.quantity())) {
                    throw new AppException("No hay suficientes existencias de " + item.product().name() + ".");
                }
                sales.insertLine(c, saleId, productId, lines.get(i));
                inventory.insert(c, productId, seller.id(), MovementType.VENTA, item.quantity(),
                        "Venta #" + saleId, now);
            }
            return saleId;
        });
    }

    public List<Sale> latest(int limit) {
        Long filter = session.sellerFilter();
        return db.query(c -> sales.latest(c, filter, limit));
    }

    public List<SaleLine> lines(long saleId) {
        Long filter = session.sellerFilter();
        return db.query(c -> sales.lines(c, saleId, filter));
    }

    public DaySummary today() {
        Long filter = session.sellerFilter();
        return db.query(c -> sales.summary(c, Clock.today(), filter));
    }
}

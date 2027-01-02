package co.sgt;

import static org.junit.jupiter.api.Assertions.*;

import co.sgt.config.Database;
import co.sgt.model.*;
import co.sgt.service.*;
import co.sgt.util.Money;
import co.sgt.util.PasswordHasher;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SgtTest {
    @TempDir Path dir;
    Database db;
    Session session = new Session();
    UserService users;
    ProductService products;
    InventoryService inventory;
    SaleService sales;

    @BeforeEach
    void setUp() {
        db = new Database(dir.resolve("test.db"));
        users = new UserService(db, session);
        products = new ProductService(db, session);
        inventory = new InventoryService(db, session);
        sales = new SaleService(db, session);
        users.login("admin", "Admin123*");
    }

    private Product create(String code, int stock) {
        products.save(new Product(0, code, "Producto " + code, "General", 1000, 1500, 0, 2), stock);
        return products.search(code).get(0);
    }

    @Test
    void passwordsAreSaltedHashes() {
        String first = PasswordHasher.hash("secreto123");
        assertNotEquals(first, PasswordHasher.hash("secreto123"));
        assertTrue(PasswordHasher.matches("secreto123", first));
        assertFalse(PasswordHasher.matches("otra", first));
    }

    @Test
    void moneyRejectsDecimals() {
        assertEquals(3500, Money.parse("3.500"));
        assertThrows(AppException.class, () -> Money.parse("3.5"));
        assertThrows(AppException.class, () -> Money.parse("-10"));
    }

    @Test
    void saleUpdatesStockHistoryAndSummary() {
        Product p = create("A1", 10);
        long id = sales.register(List.of(new CartItem(p, 3)));
        assertEquals(7, products.search("A1").get(0).stock());
        assertEquals(4500, sales.latest(5).get(0).total());
        assertEquals(1, sales.lines(id).size());
        assertEquals(MovementType.VENTA, inventory.history().get(0).type());
        assertEquals(new DaySummary(1, 0, 1, 4500), sales.today());
    }

    @Test
    void failedSaleRollsBackEverything() {
        Product a = create("A1", 10);
        Product b = create("B1", 1);
        var cart = List.of(new CartItem(a, 2), new CartItem(b, 5));
        assertThrows(AppException.class, () -> sales.register(cart));
        assertEquals(10, products.search("A1").get(0).stock());
        assertTrue(sales.latest(5).isEmpty());
        assertEquals(2, inventory.history().size());
    }

    @Test
    void stockNeverGoesNegative() {
        Product p = create("A1", 2);
        assertThrows(AppException.class,
                () -> inventory.register(p.id(), MovementType.SALIDA, 3, "Daño"));
        inventory.register(p.id(), MovementType.ENTRADA, 3, "Compra");
        assertEquals(5, products.search("A1").get(0).stock());
    }

    @Test
    void codesAreUniqueAndDeleteKeepsHistory() {
        Product p = create("A1", 5);
        assertThrows(AppException.class, () -> create("a1", 1));
        sales.register(List.of(new CartItem(p, 1)));
        products.delete(p.id());
        assertTrue(products.search("").isEmpty());
        assertEquals(1, sales.latest(5).size());
    }

    @Test
    void sellerHasLimitedAccess() {
        Product p = create("A1", 5);
        sales.register(List.of(new CartItem(p, 1)));
        long adminSale = sales.latest(1).get(0).id();
        users.save(0, "ana", "Ana Ruiz", Role.VENDEDOR, true, "clave-segura");
        users.login("ana", "clave-segura");
        assertThrows(AppException.class, users::all);
        assertThrows(AppException.class, () -> products.delete(p.id()));
        assertTrue(sales.latest(5).isEmpty());
        assertTrue(sales.lines(adminSale).isEmpty());
        sales.register(List.of(new CartItem(p, 1)));
        assertEquals(1, sales.today().salesToday());
    }

    @Test
    void inactiveAccountsAndSelfDemotion() {
        users.save(0, "ana", "Ana Ruiz", Role.VENDEDOR, false, "clave-segura");
        assertThrows(AppException.class, () -> users.login("ana", "clave-segura"));
        long me = session.require().id();
        assertThrows(AppException.class,
                () -> users.save(me, "admin", "Admin", Role.VENDEDOR, true, ""));
    }

    @Test
    void dataPersistsAfterReopening() {
        create("A1", 4);
        var reopened = new ProductService(new Database(dir.resolve("test.db")), session);
        assertEquals(4, reopened.search("A1").get(0).stock());
    }
}

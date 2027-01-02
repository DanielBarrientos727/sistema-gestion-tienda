package co.sgt.config;

import co.sgt.service.InventoryService;
import co.sgt.service.ProductService;
import co.sgt.service.SaleService;
import co.sgt.service.Session;
import co.sgt.service.UserService;

/** Crea y comparte las dependencias de la aplicación. */
public record Services(Session session, UserService users, ProductService products,
                       InventoryService inventory, SaleService sales) {
    public static Services create(Database db) {
        Session session = new Session();
        return new Services(session, new UserService(db, session), new ProductService(db, session),
                new InventoryService(db, session), new SaleService(db, session));
    }
}

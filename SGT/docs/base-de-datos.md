# Base de datos

El esquema está en `src/main/resources/co/sgt/schema.sql` y se aplica al iniciar.

    categories 1─N products 1─N sale_details N─1 sales N─1 users
                    products 1─N inventory_movements N─1 users

| Tabla | Contenido |
|---|---|
| `users` | usuario único, hash, rol, estado |
| `categories` | nombre único |
| `products` | código único, precios, stock, mínimo, `active` (retiro lógico) |
| `sales` | vendedor, fecha local, total |
| `sale_details` | producto, nombre y precio al momento de vender, cantidad |
| `inventory_movements` | ENTRADA, SALIDA o VENTA, cantidad, motivo, usuario |

Las claves foráneas se activan en cada conexión. Aún no hay migraciones de esquema.

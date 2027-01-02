# Arquitectura

    view  →  service  →  repository  →  SQLite

| Paquete | Responsabilidad |
|---|---|
| `model` | Entidades inmutables (records) |
| `repository` | SQL parametrizado; recibe la conexión para compartir transacciones |
| `service` | Validaciones, permisos y transacciones |
| `view` | Pantallas JavaFX y sus eventos |
| `config` | Conexión, esquema y creación de dependencias |
| `util` | Contraseñas, dinero y números |

## Decisiones
- **Sin FXML ni paquete `controller`:** cada vista se define en Java y maneja sus eventos; así no se
  duplica cada pantalla en dos archivos. Si crecen, se puede separar el controlador.
- **Permisos en los servicios:** ocultar un botón no es control de acceso.
- **Venta atómica:** cabecera, detalle, stock y movimientos se confirman juntos o se revierten.
- **Stock:** solo cambia con movimientos o ventas y nunca puede ser negativo.
- **Hilo único:** las consultas corren en el hilo de JavaFX, suficiente para una tienda pequeña.

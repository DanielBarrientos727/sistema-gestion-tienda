# SGT — Sistema de Gestión para Tienda (0.1)

Aplicación de escritorio, local y sin Internet, para pequeñas tiendas. Proyecto académico del
Tecnólogo en Análisis y Desarrollo de Software (ADSO) del SENA.

## Características
- Inicio de sesión con roles (administrador y vendedor) y contraseñas con PBKDF2.
- Resumen del día: productos, existencias bajas, ventas, ingresos y últimas ventas.
- Productos y categorías, con búsqueda por nombre o código.
- Inventario: entradas, salidas e historial.
- Punto de venta transaccional e historial con detalle.
- Gestión de usuarios.

## Tecnologías
Java 21, JavaFX 21, Maven, SQLite (JDBC) y JUnit 5.

## Instalación y ejecución
Requisitos: JDK 21 o superior y Maven 3.8+. La **primera** compilación necesita Internet para que
Maven descargue las dependencias; después la aplicación funciona sin conexión.

En Fedora:

    sudo dnf install java-21-openjdk-devel maven
    mvn -version          # debe indicar Java 21 o superior

Desde la carpeta del proyecto:

    mvn clean test        # compila y prueba
    mvn javafx:run        # abre SGT

Sin conexión, una vez descargado todo: `mvn -o javafx:run`.

## Acceso de demostración
| Usuario | Contraseña |
|---------|------------|
| `admin` | `Admin123*` |

Se crea solo cuando la base está vacía. **Cámbiala** en Usuarios → Editar.

## Datos
La base se crea en `~/.sgt/sgt.db`. Para usar otra ruta:
`mvn javafx:run -Dsgt.db=/ruta/tienda.db`. Para respaldar, cierra SGT y copia el archivo.

## Permisos
| Función | Administrador | Vendedor |
|---|---|---|
| Vender | Sí | Sí |
| Ver ventas y resumen de ingresos | Todas | Solo las propias |
| Ver productos e inventario | Sí | Sí (sin precio de compra) |
| Modificar productos, inventario y usuarios | Sí | No |

## Limitaciones de la 0.1
- Precios en pesos enteros; sin impuestos, descuentos, anulaciones ni devoluciones.
- No hay edición de categorías (se crean al escribirlas en un producto).
- El código de un producto retirado no se puede reutilizar.
- No hay bloqueo por intentos fallidos ni cambio de contraseña por el propio vendedor.
- El historial muestra las últimas 500 ventas y movimientos.

## Licencia
GPL-3.0-only. Consulta [LICENSE](LICENSE).

# Requisitos

## Backlog (Scrum)
| ID | Historia | Criterio de aceptación |
|---|---|---|
| H1 | Como usuario quiero iniciar sesión | Las cuentas inactivas no entran |
| H2 | Como admin quiero gestionar productos | Códigos únicos; el historial no se borra |
| H3 | Como admin quiero mover inventario | El stock nunca es negativo |
| H4 | Como vendedor quiero registrar ventas | Descuenta stock en una transacción |
| H5 | Como admin quiero ver el resumen del día | Datos leídos de SQLite |
| H6 | Como admin quiero gestionar usuarios | Siempre queda un admin activo |

## Orden de sprints propuesto
1. Esquema, autenticación y usuarios.
2. Productos e inventario.
3. Ventas, resumen, pruebas y documentación.

## No funcionales
Funcionamiento local, contraseñas nunca en texto plano, consultas parametrizadas.

## Fuera de alcance
Facturación electrónica, DIAN, pagos, nube y sucursales.

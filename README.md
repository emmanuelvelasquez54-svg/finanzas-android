# Finanzas
Tu dinero, bajo control. Android, Kotlin, Compose, COP.

## Estado (Etapa 2: parcial)
Hecho: cuentas, ingresos, gastos, transferencias, edición, búsqueda y filtro.
Pendiente: categorías propias, ajustes, reembolsos, duplicar, etiquetas, comprobantes, archivar cuentas.

Etapa 3 (parcial): presupuestos mensuales por categoría y metas de ahorro.

Deudas con abonos y pagos programados. Tarjetas: compra = gasto; pago = transferencia a la tarjeta.

Estadísticas mensuales y exportación CSV. Informe PDF y calendario de pagos. Pendiente: Excel.

Avisos diarios de pagos y widget.

PIN y huella (no cifra la base de datos).

Categorías propias y cuotas sin intereses.

Widgets de saldo, presupuesto y ahorro.

## Arquitectura
Compose + ViewModel + Room; reglas en `domain/`.

## Compilar
JDK 17 y Gradle 8.9: `gradle :app:assembleDebug`. Requiere Android 8 o superior.

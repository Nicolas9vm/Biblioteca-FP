# Resultados de pruebas — v1.2 (plazo de devolución y préstamos vencidos)

Issue: #6 · Rama: `test/6-pruebas-plazos` · Fecha de ejecución: AAAA-MM-DD · Entorno: JDK 21

## 1. Pruebas automáticas

Las pruebas nuevas usan **fechas fijas** (1 de abril de 2027 como «hoy»), por lo que el resultado no depende de la fecha del sistema.

Resultado real:

```text
PASS: Alta e identificadores únicos
PASS: Disponibilidad inicial
PASS: Préstamo
PASS: Rechazar préstamo duplicado
PASS: No eliminar un libro prestado
PASS: Devolución
PASS: Rechazar devolución duplicada
PASS: Eliminar libro disponible
PASS: ID inexistente
PASS: Validación de título vacío
PASS: Búsqueda por parte del título
PASS: Búsqueda por autor sin distinguir mayúsculas
PASS: Búsqueda ignorando tildes
PASS: Búsqueda sin resultados
PASS: Se encuentran también los libros prestados
PASS: Texto de búsqueda vacío rechazado
PASS: Libro disponible sin fecha de devolución
PASS: Préstamo con fecha límite a 14 días
PASS: El día límite no está vencido
PASS: Solo vence el préstamo antiguo
PASS: El vencido es el libro correcto
PASS: Devolver elimina la fecha límite
PASS: Un libro devuelto no figura como vencido
23 pruebas superadas.
```

**Resumen:** 23 pruebas superadas (16 anteriores + 7 nuevas). Sin fallos.

## 2. Casos manuales nuevos

| ID  | Acción                              | Resultado esperado                                  | Resultado obtenido                                | Estado |
| --- | ----------------------------------- | --------------------------------------------------- | ------------------------------------------------- | ------ |
| T15 | Prestar el libro 1 a «Ana» y listar | El listado muestra la fecha límite (hoy + 14 días). | «Prestado a Ana (devolver antes del AAAA-MM-DD)». | PASS   |
| T16 | Opción 7 con un préstamo reciente   | «No hay préstamos vencidos.»                        | Se muestra ese mensaje.                           | PASS   |
| T17 | Devolver el libro 1 y listar        | Vuelve a «Disponible», sin fecha.                   | «Disponible».                                     | PASS   |

Nota: el vencimiento real solo puede comprobarse a mano esperando 15 días; por eso se cubre con pruebas automáticas de fecha fija.

## 3. Evidencia de la sesión manual

Entrada simulada: `3, 1, Ana, 1, 7, 4, 1, 1, 0`.

```text
Opción: ID: Nombre del prestatario: Préstamo registrado.
Opción: 1 | Don Quijote de la Mancha | Miguel de Cervantes | Prestado a Ana (devolver antes del AAAA-MM-DD)
2 | La metamorfosis | Franz Kafka | Disponible
Opción: No hay préstamos vencidos.
Opción: ID: Devolución registrada.
Opción: 1 | Don Quijote de la Mancha | Miguel de Cervantes | Disponible
2 | La metamorfosis | Franz Kafka | Disponible
Opción: Hasta pronto.
```

## 4. Conclusión

Se cumplen los criterios de aceptación de las Issues #4 y #5: se calcula la fecha límite a 14 días, se muestra en el listado, la opción 7 detecta únicamente los préstamos con fecha anterior a hoy y devolver borra la fecha.

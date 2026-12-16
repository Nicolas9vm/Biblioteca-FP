# Diseño v1.2 — Plazo de devolución y préstamos vencidos

Issue: #4 · Milestone: v1.2 · Estado: diseño

## 1. Objetivo

Registrar la fecha límite de devolución de cada préstamo y permitir consultar qué libros están vencidos, para que el bibliotecario sepa a quién reclamar.

## 2. Justificación

Hasta la v1.1 un libro prestado solo guarda el nombre del prestatario. No hay forma de saber cuánto lleva prestado ni si debería haberse devuelto ya. Es una necesidad real de cualquier biblioteca y es la base natural para futuras mejoras (avisos, sanciones o historial).

## 3. Requisitos funcionales

| ID  | Requisito                                                                                                   |
| --- | ----------------------------------------------------------------------------------------------------------- |
| RF1 | Al prestar un libro se calcula la fecha límite: fecha del préstamo + 14 días.                               |
| RF2 | El plazo (14 días) se define en una constante `PLAZO_DIAS` de `Biblioteca`.                                 |
| RF3 | El listado muestra la fecha límite de los libros prestados.                                                 |
| RF4 | Al devolver un libro, su fecha límite se elimina.                                                           |
| RF5 | Nueva opción de menú «Ver préstamos vencidos».                                                              |
| RF6 | Un préstamo está vencido solo si la fecha límite es **anterior** a hoy (el día límite aún no está vencido). |
| RF7 | Si no hay préstamos vencidos se muestra «No hay préstamos vencidos.»                                        |

## 4. Requisitos no funcionales

- Se usa `java.time.LocalDate`; no se añaden dependencias.
- Para poder probar el comportamiento sin esperar 15 días reales, los métodos reciben la fecha «de hoy» como parámetro opcional.
- Los libros disponibles tienen `fechaDevolucion` igual a `null`, igual que `prestatario`.

## 5. Archivos afectados

| Archivo                                    | Cambio previsto                                                              |
| ------------------------------------------ | ---------------------------------------------------------------------------- |
| `src/main/java/biblioteca/Libro.java`      | Nuevo componente `LocalDate fechaDevolucion` en el record.                   |
| `src/main/java/biblioteca/Biblioteca.java` | Constante `PLAZO_DIAS`, `prestar(id, persona, hoy)` y `listarVencidos(hoy)`. |
| `src/main/java/biblioteca/Main.java`       | Mostrar la fecha límite y nueva opción 7.                                    |
| `tests/BibliotecaTest.java`                | Pruebas de plazos y vencimientos con fechas fijas.                           |
| `tests/resultados-v1.2.md`                 | Registro de resultados.                                                      |
| `README.md`                                | Documentar la opción 7 y la versión 1.2.                                     |

# Pruebas de Biblioteca-FP

Ejecutar las pruebas automatizadas indicadas en el README principal. No requieren dependencias adicionales.

## Casos manuales iniciales

| ID  | Acción                                                    | Resultado esperado                                                                                           |
| --- | --------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------ |
| T01 | Arrancar y listar                                         | Dos libros disponibles de ejemplo.                                                                           |
| T02 | Añadir libro con título y autor                           | Nuevo libro con ID único.                                                                                    |
| T03 | Prestar libro disponible                                  | Figura el nombre del prestatario.                                                                            |
| T04 | Intentar volver a prestar ese libro                       | Operación rechazada.                                                                                         |
| T05 | Intentar eliminar libro prestado                          | Operación rechazada.                                                                                         |
| T06 | Devolver libro                                            | Disponible de nuevo.                                                                                         |
| T07 | Eliminar libro disponible                                 | Desaparece del catálogo.                                                                                     |
| T08 | Introducir ID inexistente o texto en lugar del ID         | Mensaje de error; el programa continúa.                                                                      |
| T09 | Introducir título vacío                                   | Alta rechazada.                                                                                              |
| T10 | Salir y reiniciar                                         | v1.0–v1.2: se restaura el catálogo inicial. **Desde v1.3:** se conservan los datos de `data/biblioteca.csv`. |
| T11 | Buscar `kafka` (opción 6, v1.1)                           | Aparece «La metamorfosis».                                                                                   |
| T12 | Buscar `CERVÁNTES` (v1.1)                                 | Se ignoran mayúsculas y tildes; aparece Cervantes.                                                           |
| T13 | Buscar `zzz` (v1.1)                                       | «Sin resultados.»                                                                                            |
| T14 | Buscar con texto vacío (v1.1)                             | Mensaje de error; el programa continúa.                                                                      |
| T15 | Prestar el libro 1 y listar (v1.2)                        | Aparece la fecha límite (hoy + 14 días).                                                                     |
| T16 | Opción 7 con préstamos recientes (v1.2)                   | «No hay préstamos vencidos.»                                                                                 |
| T17 | Devolver el libro prestado y listar (v1.2)                | «Disponible», sin fecha límite.                                                                              |
| T18 | Añadir libro con «;» en el título, prestar y salir (v1.3) | Se crea `data/biblioteca.csv` con todos los libros.                                                          |
| T19 | Reiniciar y listar (v1.3)                                 | Libros y préstamos recuperados.                                                                              |
| T20 | Corromper el archivo y arrancar (v1.3)                    | Mensaje de error; el archivo no se sobrescribe.                                                              |

Para cada nueva Milestone, añadir casos de prueba y registrar resultados esperados, obtenidos y PASS/FAIL.

## Informes de resultados

- [v1.1 — Búsqueda por título y autor](resultados-v1.1.md)
- [v1.2 — Plazo de devolución y préstamos vencidos](resultados-v1.2.md)
- [v1.3 — Persistencia en archivo](resultados-v1.3.md)

# Resultados de pruebas — v1.1 (búsqueda por título y autor)

Issue: #3 · Rama: `test/3-pruebas-busqueda` · Fecha de ejecución: AAAA-MM-DD · Entorno: JDK 21

## 1. Pruebas automáticas

Comandos (ver README principal):

```sh
javac -encoding UTF-8 -d out src/main/java/biblioteca/*.java
javac -encoding UTF-8 -cp out -d out tests/BibliotecaTest.java
java -cp out BibliotecaTest
```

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
16 pruebas superadas.
```

**Resumen:** 16 pruebas superadas (10 de la v1.0 + 6 nuevas). Sin fallos.

## 2. Casos manuales nuevos

| ID  | Acción                   | Resultado esperado                                  | Resultado obtenido                                                    | Estado |
| --- | ------------------------ | --------------------------------------------------- | --------------------------------------------------------------------- | ------ |
| T11 | Opción 6 con `kafka`     | Muestra «La metamorfosis».                          | Aparece el libro con ID 2.                                            | PASS   |
| T12 | Opción 6 con `CERVÁNTES` | Encuentra a Cervantes (ignora mayúsculas y tildes). | Aparece «Don Quijote de la Mancha».                                   | PASS   |
| T13 | Opción 6 con `zzz`       | Mensaje «Sin resultados.»                           | Se muestra «Sin resultados.»                                          | PASS   |
| T14 | Opción 6 con texto vacío | Mensaje de error y el programa continúa.            | «Entrada no válida: El texto no puede estar vacío.» y vuelve al menú. | PASS   |

## 3. Evidencia de la sesión manual

Entrada simulada: `6, kafka, 6, CERVÁNTES, 6, zzz, 6, (vacío), 0`.

```text
Opción: Texto a buscar: 2 | La metamorfosis | Franz Kafka | Disponible
Opción: Texto a buscar: 1 | Don Quijote de la Mancha | Miguel de Cervantes | Disponible
Opción: Texto a buscar: Sin resultados.
Opción: Texto a buscar: Entrada no válida: El texto no puede estar vacío.
Opción: Hasta pronto.
```

## 4. Conclusión

Se cumplen los criterios de aceptación de las Issues #1 y #2: la búsqueda funciona por título y autor, ignora mayúsculas y tildes, informa cuando no hay resultados y rechaza el texto vacío.

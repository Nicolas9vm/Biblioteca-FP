# Resultados de pruebas — v1.3 (persistencia en archivo)

Issue: #9 · Rama: `test/9-pruebas-persistencia` · Fecha de ejecución: AAAA-MM-DD · Entorno: JDK 21

## 1. Pruebas automáticas

Las pruebas de persistencia usan un **archivo temporal** (no tocan `data/biblioteca.csv`) y lo borran al terminar.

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
PASS: Guardar y cargar conserva todos los datos
PASS: Se conservan ';' y tildes en el título
PASS: Se conserva la fecha de devolución
PASS: Los nuevos IDs continúan tras cargar
PASS: Archivo inexistente: catálogo vacío
PASS: Archivo dañado lanza IOException
PASS: El archivo dañado no se sobrescribe
30 pruebas superadas.
```

**Resumen:** 30 pruebas superadas (23 anteriores + 7 nuevas). Sin fallos.

## 2. Casos manuales nuevos

| ID                | Acción                                                           | Resultado esperado                                          | Resultado obtenido                                               | Estado |
| ----------------- | ---------------------------------------------------------------- | ----------------------------------------------------------- | ---------------------------------------------------------------- | ------ |
| T18               | Añadir un libro con «;» en el título, prestar el libro 1 y salir | Se crea `data/biblioteca.csv` con los 3 libros.             | Archivo creado (ver evidencia B).                                | PASS   |
| T19               | Volver a arrancar y listar                                       | Los 3 libros y el préstamo siguen ahí.                      | Catálogo cargado con los 3 libros y el préstamo de «María José». | PASS   |
| T20               | Corromper el archivo y arrancar                                  | Mensaje de error; el programa termina sin tocar el archivo. | Mensaje de error y el archivo conserva su contenido.             | PASS   |
| T10 (actualizado) | Salir y reiniciar                                                | Los datos se conservan (ya hay persistencia).               | Se conservan.                                                    | PASS   |

## 3. Evidencias

**A. Primera sesión** (añadir libro con «;» y prestar el libro 1):

```text
Opción: Título: Autor: Libro añadido. ID: 3
Opción: ID: Nombre del prestatario: Préstamo registrado.
Opción: Hasta pronto.
```

**B. Contenido de `data/biblioteca.csv`:**

```text
1;Don+Quijote+de+la+Mancha;Miguel+de+Cervantes;Mar%C3%ADa+Jos%C3%A9;AAAA-MM-DD
2;La+metamorfosis;Franz+Kafka;;
3;La+casa+de+Bernarda+Alba%3B+drama;Federico+Garc%C3%ADa+Lorca;;
```

**C. Segunda sesión** (se recuperan los datos):

```text
Catálogo cargado desde data/biblioteca.csv
Opción: 1 | Don Quijote de la Mancha | Miguel de Cervantes | Prestado a María José (devolver antes del AAAA-MM-DD)
2 | La metamorfosis | Franz Kafka | Disponible
3 | La casa de Bernarda Alba; drama | Federico García Lorca | Disponible
Opción: Hasta pronto.
```

**D. Archivo dañado** (contenido: `datos corruptos`):

```text
No se pudo cargar el catálogo (el archivo no se modifica): Línea con formato incorrecto: datos corruptos
```

Contenido del archivo después de ejecutar el programa: `datos corruptos` (sin cambios).

## 4. Conclusión

Se cumplen los criterios de aceptación de las Issues #7 y #8: los libros, préstamos y fechas sobreviven al reinicio, los IDs no chocan, los caracteres especiales se conservan y un archivo dañado no se sobrescribe. `data/` no aparece en `git status`.

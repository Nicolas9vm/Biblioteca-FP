# Diseño v1.3 — Persistencia del catálogo en archivo

Issue: #7 · Milestone: v1.3 · Estado: diseño

## 1. Objetivo

Guardar el catálogo y los préstamos en un archivo para que los datos no se pierdan al cerrar el programa y se recuperen al volver a abrirlo.

## 2. Justificación

Hasta la v1.2 todos los datos residen en RAM y se pierden al salir (caso T10 de las pruebas). Un gestor de biblioteca que olvida sus libros y préstamos no es utilizable en la práctica. La persistencia en un archivo de texto no necesita base de datos ni dependencias, en línea con el resto del proyecto.

## 3. Requisitos funcionales

| ID  | Requisito                                                                             |
| --- | ------------------------------------------------------------------------------------- |
| RF1 | El catálogo se guarda en `data/biblioteca.csv`.                                       |
| RF2 | Al arrancar, si el archivo existe, se carga el catálogo desde él.                     |
| RF3 | Si el archivo no existe, se crea el catálogo inicial con los dos libros de ejemplo.   |
| RF4 | Tras cada cambio correcto (añadir, prestar, devolver, eliminar) se guarda el archivo. |
| RF5 | Se conservan todos los campos: ID, título, autor, prestatario y fecha de devolución.  |
| RF6 | Los nuevos IDs continúan desde el mayor ID cargado.                                   |
| RF7 | Si el archivo está dañado, el programa informa del error y **no lo sobrescribe**.     |
| RF8 | Los títulos y nombres con `;` o caracteres especiales (ñ, tildes) deben conservarse.  |

## 4. Requisitos no funcionales

- Solo biblioteca estándar (`java.nio.file`, `java.net.URLEncoder`).
- Codificación UTF-8.
- La carpeta `data/` ya está excluida por `.gitignore`: los datos locales no se suben al repositorio.

## 5. Archivos afectados

| Archivo                                    | Cambio previsto                                                        |
| ------------------------------------------ | ---------------------------------------------------------------------- |
| `src/main/java/biblioteca/Biblioteca.java` | Métodos `guardar(Path)` y `cargar(Path)` y auxiliares de codificación. |
| `src/main/java/biblioteca/Main.java`       | Cargar al arrancar y guardar tras cada cambio.                         |
| `tests/BibliotecaTest.java`                | Pruebas con un archivo temporal.                                       |
| `tests/resultados-v1.3.md`                 | Registro de resultados.                                                |
| `tests/README.md`                          | Actualizar el caso T10 (ya hay persistencia).                          |
| `README.md`                                | Documentar la persistencia y la versión 1.3.                           |

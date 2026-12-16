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

## 6. Formato del archivo

Una línea por libro, cinco campos separados por `;`. Los textos (título, autor, prestatario) se codifican con `URLEncoder` para que un `;` dentro del título no rompa el formato. Los campos vacíos indican `null`.

```
1;Don+Quijote+de+la+Mancha;Miguel+de+Cervantes;Ana;2027-07-15
2;La+metamorfosis;Franz+Kafka;;
```

| Campo | Contenido                                                  |
| ----- | ---------------------------------------------------------- |
| 1     | ID (entero)                                                |
| 2     | Título codificado                                          |
| 3     | Autor codificado                                           |
| 4     | Prestatario codificado, vacío si está disponible           |
| 5     | Fecha de devolución `AAAA-MM-DD`, vacía si está disponible |

## 7. Flujo de ejecución

1. `Main` comprueba si existe `data/biblioteca.csv`.
2. Si existe → `Biblioteca.cargar`; si falla, muestra el error y termina sin tocar el archivo.
3. Si no existe → se añaden los dos libros de ejemplo.
4. Tras cada operación que modifica el catálogo → `Biblioteca.guardar`.

## 8. Casos límite

| Situación                                       | Comportamiento esperado                               |
| ----------------------------------------------- | ----------------------------------------------------- |
| Primera ejecución sin `data/`                   | Catálogo inicial y creación de la carpeta al guardar. |
| Título con `;`                                  | Se guarda y se recupera igual.                        |
| Archivo con líneas incorrectas                  | Mensaje de error, programa termina, archivo intacto.  |
| Carpeta `data/` borrada con el programa abierto | Se vuelve a crear al guardar.                         |

## 9. Criterios de aceptación

- [ ] Los libros añadidos siguen en la lista tras cerrar y reabrir el programa.
- [ ] Los préstamos y sus fechas límite se conservan.
- [ ] Los IDs nuevos no chocan con los existentes.
- [ ] Un archivo dañado no se sobrescribe.
- [ ] `data/` no aparece en `git status`.

# Diseño v1.1 — Búsqueda de libros por título y autor

Issue: #1 · Milestone: v1.1 · Estado: diseño

## 1. Objetivo

Permitir al bibliotecario localizar libros escribiendo solo una parte del título o del autor, sin tener que listar todo el catálogo. La búsqueda no distingue mayúsculas de minúsculas ni tildes (`cervántes` encuentra `Cervantes`).

## 2. Justificación

Con el catálogo completo en pantalla (opción 1) encontrar un libro es lento cuando hay muchos ejemplares. La búsqueda es la mejora con mayor impacto en el uso diario y no exige cambiar el modelo de datos, por lo que es un punto de partida de bajo riesgo para las siguientes versiones.

## 3. Requisitos funcionales

| ID  | Requisito                                                                                    |
| --- | -------------------------------------------------------------------------------------------- |
| RF1 | El sistema debe ofrecer una opción de menú «Buscar libros».                                  |
| RF2 | La búsqueda debe comparar el texto con el título **y** con el autor.                         |
| RF3 | La comparación debe ignorar mayúsculas, minúsculas y tildes.                                 |
| RF4 | Debe aceptar coincidencias parciales (basta con que el texto esté contenido).                |
| RF5 | Debe mostrar los resultados con el mismo formato que el listado (ID, título, autor, estado). |
| RF6 | Si no hay resultados debe mostrar el mensaje «Sin resultados.»                               |
| RF7 | Un texto vacío debe rechazarse con el mensaje de error habitual.                             |

## 4. Requisitos no funcionales

- No se añaden dependencias externas (solo la biblioteca estándar de Java).
- La búsqueda no modifica el catálogo.
- El código nuevo debe respetar el estilo actual (métodos públicos en `Biblioteca`, entrada/salida en `Main`).

## 5. Archivos afectados

| Archivo                                    | Cambio previsto                                                     |
| ------------------------------------------ | ------------------------------------------------------------------- |
| `src/main/java/biblioteca/Biblioteca.java` | Nuevo método `buscar(String texto)` y método auxiliar `normalizar`. |
| `src/main/java/biblioteca/Main.java`       | Nueva opción 6 del menú y método auxiliar `imprimir(Libro)`.        |
| `tests/BibliotecaTest.java`                | Pruebas automáticas de la búsqueda.                                 |
| `tests/resultados-v1.1.md`                 | Registro de resultados de las pruebas.                              |
| `README.md`                                | Documentar la opción 6 y la versión 1.1.                            |

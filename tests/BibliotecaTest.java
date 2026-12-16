import biblioteca.Biblioteca;
import biblioteca.Libro;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public class BibliotecaTest {
    private static int pruebas = 0;

    private static void comprobar(boolean condicion, String nombre) {
        if (!condicion)
            throw new AssertionError(nombre);
        pruebas++;
        System.out.println("PASS: " + nombre);
    }

    public static void main(String[] args) throws IOException {
        Biblioteca b = new Biblioteca();
        Libro a = b.agregar("Libro A", "Autor A");
        Libro c = b.agregar("Libro B", "Autor B");
        comprobar(a.id() != c.id() && b.listar().size() == 2, "Alta e identificadores únicos");
        comprobar(a.disponible(), "Disponibilidad inicial");
        comprobar(b.prestar(a.id(), "Ana") && !b.listar().get(0).disponible(), "Préstamo");
        comprobar(!b.prestar(a.id(), "Luis"), "Rechazar préstamo duplicado");
        comprobar(!b.eliminar(a.id()), "No eliminar un libro prestado");
        comprobar(b.devolver(a.id()) && b.listar().get(0).disponible(), "Devolución");
        comprobar(!b.devolver(a.id()), "Rechazar devolución duplicada");
        comprobar(b.eliminar(a.id()) && b.listar().size() == 1, "Eliminar libro disponible");
        comprobar(!b.prestar(999, "Ana") && !b.devolver(999) && !b.eliminar(999), "ID inexistente");
        boolean invalido = false;
        try {
            b.agregar(" ", "Autor");
        } catch (IllegalArgumentException ex) {
            invalido = true;
        }
        comprobar(invalido && b.listar().size() == 1, "Validación de título vacío");
        probarBusqueda();
        probarPlazos();
        probarPersistencia();
        System.out.println(pruebas + " pruebas superadas.");
    }

    /** v1.1 — Búsqueda por título y autor. */
    private static void probarBusqueda() {
        Biblioteca b = new Biblioteca();
        b.agregar("Don Quijote de la Mancha", "Miguel de Cervantes");
        b.agregar("La metamorfosis", "Franz Kafka");
        b.agregar("El proceso", "Franz Kafka");
        comprobar(b.buscar("quijote").size() == 1, "Búsqueda por parte del título");
        comprobar(b.buscar("KAFKA").size() == 2, "Búsqueda por autor sin distinguir mayúsculas");
        comprobar(b.buscar("Cervántes").size() == 1, "Búsqueda ignorando tildes");
        comprobar(b.buscar("zzz").isEmpty(), "Búsqueda sin resultados");
        b.prestar(2, "Ana");
        comprobar(b.buscar("metamorfosis").get(0).prestatario().equals("Ana"),
                "Se encuentran también los libros prestados");
        boolean invalido = false;
        try {
            b.buscar("  ");
        } catch (IllegalArgumentException ex) {
            invalido = true;
        }
        comprobar(invalido, "Texto de búsqueda vacío rechazado");
    }

    /** v1.2 — Plazo de devolución y préstamos vencidos (fechas fijas). */
    private static void probarPlazos() {
        Biblioteca b = new Biblioteca();
        Libro l1 = b.agregar("Libro 1", "Autor 1");
        Libro l2 = b.agregar("Libro 2", "Autor 2");
        LocalDate hoy = LocalDate.of(2027, 4, 1);
        comprobar(l1.fechaDevolucion() == null, "Libro disponible sin fecha de devolución");
        b.prestar(l1.id(), "Ana", hoy);
        comprobar(b.listar().get(0).fechaDevolucion().equals(hoy.plusDays(Biblioteca.PLAZO_DIAS)),
                "Préstamo con fecha límite a 14 días");
        b.prestar(l2.id(), "Luis", hoy.plusDays(10));
        comprobar(b.listarVencidos(hoy.plusDays(Biblioteca.PLAZO_DIAS)).isEmpty(), "El día límite no está vencido");
        comprobar(b.listarVencidos(hoy.plusDays(15)).size() == 1, "Solo vence el préstamo antiguo");
        comprobar(b.listarVencidos(hoy.plusDays(15)).get(0).id() == l1.id(), "El vencido es el libro correcto");
        comprobar(b.devolver(l1.id()) && b.listar().get(0).fechaDevolucion() == null,
                "Devolver elimina la fecha límite");
        comprobar(b.listarVencidos(hoy.plusDays(15)).isEmpty(), "Un libro devuelto no figura como vencido");
    }

    /** v1.3 — Persistencia en archivo (usa un archivo temporal). */
    private static void probarPersistencia() throws IOException {
        Path archivo = Files.createTempFile("biblioteca-test", ".csv");
        try {
            Biblioteca origen = new Biblioteca();
            Libro a = origen.agregar("Título; con punto y coma", "Autor Ñandú");
            origen.agregar("Libro B", "Autor B");
            origen.prestar(a.id(), "María José", LocalDate.of(2027, 7, 1));
            origen.guardar(archivo);

            Biblioteca copia = new Biblioteca();
            copia.cargar(archivo);
            comprobar(copia.listar().equals(origen.listar()), "Guardar y cargar conserva todos los datos");
            comprobar(copia.listar().get(0).titulo().equals("Título; con punto y coma"),
                    "Se conservan ';' y tildes en el título");
            comprobar(copia.listar().get(0).fechaDevolucion().equals(LocalDate.of(2027, 7, 15)),
                    "Se conserva la fecha de devolución");
            comprobar(copia.agregar("Libro C", "Autor C").id() == 3, "Los nuevos IDs continúan tras cargar");

            Files.delete(archivo);
            Biblioteca vacia = new Biblioteca();
            vacia.cargar(archivo);
            comprobar(vacia.listar().isEmpty(), "Archivo inexistente: catálogo vacío");

            Files.writeString(archivo, "esto no es un CSV\n");
            boolean error = false;
            try {
                vacia.cargar(archivo);
            } catch (IOException ex) {
                error = true;
            }
            comprobar(error, "Archivo dañado lanza IOException");
            comprobar(Files.readString(archivo).equals("esto no es un CSV\n"), "El archivo dañado no se sobrescribe");
        } finally {
            Files.deleteIfExists(archivo);
        }
    }
}

import biblioteca.Biblioteca;
import biblioteca.Libro;

public class BibliotecaTest {
    private static int pruebas = 0;

    private static void comprobar(boolean condicion, String nombre) {
        if (!condicion)
            throw new AssertionError(nombre);
        pruebas++;
        System.out.println("PASS: " + nombre);
    }

    public static void main(String[] args) {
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
}

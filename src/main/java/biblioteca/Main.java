package biblioteca;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

/** Interfaz de consola. */
public class Main {
    private static final Path ARCHIVO = Path.of("data", "biblioteca.csv");

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        if (Files.exists(ARCHIVO)) {
            try {
                biblioteca.cargar(ARCHIVO);
                System.out.println("Catálogo cargado desde " + ARCHIVO);
            } catch (IOException ex) {
                System.out.println("No se pudo cargar el catálogo (el archivo no se modifica): " + ex.getMessage());
                return;
            }
        } else {
            biblioteca.agregar("Don Quijote de la Mancha", "Miguel de Cervantes");
            biblioteca.agregar("La metamorfosis", "Franz Kafka");
        }
        try (Scanner entrada = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== Biblioteca-FP v1.3 ===");
                System.out.println(
                        "1. Listar libros\n2. Añadir libro\n3. Prestar libro\n4. Devolver libro\n5. Eliminar libro\n6. Buscar libros\n7. Ver préstamos vencidos\n0. Salir");
                System.out.print("Opción: ");
                if (!entrada.hasNextLine())
                    return;
                String opcion = entrada.nextLine().strip();
                try {
                    switch (opcion) {
                        case "1" -> {
                            if (biblioteca.listar().isEmpty())
                                System.out.println("Catálogo vacío.");
                            for (Libro libro : biblioteca.listar())
                                imprimir(libro);
                        }
                        case "2" -> {
                            String titulo = leer(entrada, "Título: ");
                            String autor = leer(entrada, "Autor: ");
                            Libro libro = biblioteca.agregar(titulo, autor);
                            System.out.println("Libro añadido. ID: " + libro.id());
                            guardar(biblioteca);
                        }
                        case "3" -> {
                            int id = Integer.parseInt(leer(entrada, "ID: "));
                            String persona = leer(entrada, "Nombre del prestatario: ");
                            boolean prestado = biblioteca.prestar(id, persona);
                            System.out
                                    .println(prestado ? "Préstamo registrado." : "Libro inexistente o no disponible.");
                            if (prestado)
                                guardar(biblioteca);
                        }
                        case "4" -> {
                            int id = Integer.parseInt(leer(entrada, "ID: "));
                            boolean devuelto = biblioteca.devolver(id);
                            System.out
                                    .println(devuelto ? "Devolución registrada." : "Libro inexistente o no prestado.");
                            if (devuelto)
                                guardar(biblioteca);
                        }
                        case "5" -> {
                            int id = Integer.parseInt(leer(entrada, "ID: "));
                            boolean eliminado = biblioteca.eliminar(id);
                            System.out.println(eliminado ? "Libro eliminado." : "Libro inexistente o prestado.");
                            if (eliminado)
                                guardar(biblioteca);
                        }
                        case "6" -> {
                            var resultados = biblioteca.buscar(leer(entrada, "Texto a buscar: "));
                            if (resultados.isEmpty())
                                System.out.println("Sin resultados.");
                            for (Libro libro : resultados)
                                imprimir(libro);
                        }
                        case "7" -> {
                            var vencidos = biblioteca.listarVencidos(LocalDate.now());
                            if (vencidos.isEmpty())
                                System.out.println("No hay préstamos vencidos.");
                            for (Libro libro : vencidos)
                                imprimir(libro);
                        }
                        case "0" -> {
                            System.out.println("Hasta pronto.");
                            return;
                        }
                        default -> System.out.println("Opción no válida.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Entrada no válida: " + ex.getMessage());
                } catch (java.util.NoSuchElementException ex) {
                    return;
                }
            }
        }
    }

    private static void guardar(Biblioteca biblioteca) {
        try {
            biblioteca.guardar(ARCHIVO);
        } catch (IOException ex) {
            System.out.println("Aviso: no se pudo guardar el catálogo: " + ex.getMessage());
        }
    }

    private static void imprimir(Libro libro) {
        String estado = libro.disponible() ? "Disponible"
                : "Prestado a " + libro.prestatario() + " (devolver antes del " + libro.fechaDevolucion() + ")";
        System.out.printf("%d | %s | %s | %s%n", libro.id(), libro.titulo(), libro.autor(), estado);
    }

    private static String leer(Scanner entrada, String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine();
    }
}

package biblioteca;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Lógica de negocio del catálogo y los préstamos. */
public class Biblioteca {

    public static final int PLAZO_DIAS = 14;
    private final Map<Integer, Libro> libros = new LinkedHashMap<>();
    private int siguienteId = 1;

    public Libro agregar(String titulo, String autor) {
        Libro libro = new Libro(siguienteId, validar(titulo), validar(autor), null, null);
        libros.put(siguienteId++, libro);
        return libro;
    }

    public List<Libro> listar() {
        return new ArrayList<>(libros.values());
    }

    /**
     * Busca libros cuyo título o autor contengan el texto, sin distinguir
     * mayúsculas ni tildes.
     */
    public List<Libro> buscar(String texto) {
        String consulta = normalizar(validar(texto));
        List<Libro> resultado = new ArrayList<>();
        for (Libro libro : libros.values()) {
            if (normalizar(libro.titulo()).contains(consulta) || normalizar(libro.autor()).contains(consulta)) {
                resultado.add(libro);
            }
        }
        return resultado;
    }

    public boolean prestar(int id, String persona) {
        return prestar(id, persona, LocalDate.now());
    }

    /**
     * Presta un libro indicando la fecha de hoy; la devolución vence PLAZO_DIAS
     * días después.
     */
    public boolean prestar(int id, String persona, LocalDate hoy) {
        Libro libro = libros.get(id);
        if (libro == null || !libro.disponible())
            return false;
        libros.put(id, new Libro(id, libro.titulo(), libro.autor(), validar(persona), hoy.plusDays(PLAZO_DIAS)));
        return true;
    }

    /**
     * Devuelve los libros prestados cuya fecha límite es anterior a la fecha
     * indicada.
     */
    public List<Libro> listarVencidos(LocalDate hoy) {
        List<Libro> vencidos = new ArrayList<>();
        for (Libro libro : libros.values()) {
            if (!libro.disponible() && libro.fechaDevolucion().isBefore(hoy))
                vencidos.add(libro);
        }
        return vencidos;
    }

    public boolean devolver(int id) {
        Libro libro = libros.get(id);
        if (libro == null || libro.disponible())
            return false;
        libros.put(id, new Libro(id, libro.titulo(), libro.autor(), null, null));
        return true;
    }

    public boolean eliminar(int id) {
        Libro libro = libros.get(id);
        if (libro == null || !libro.disponible())
            return false;
        libros.remove(id);
        return true;
    }

    private static String validar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El texto no puede estar vacío.");
        }
        return texto.strip();
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}

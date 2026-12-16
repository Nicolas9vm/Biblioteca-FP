package biblioteca;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

    /**
     * Guarda el catálogo en un archivo CSV (UTF-8):
     * id;título;autor;prestatario;fecha.
     */
    public void guardar(Path archivo) throws IOException {
        List<String> lineas = new ArrayList<>();
        for (Libro libro : libros.values()) {
            lineas.add(String.join(";",
                    String.valueOf(libro.id()),
                    codificar(libro.titulo()),
                    codificar(libro.autor()),
                    codificar(libro.prestatario()),
                    libro.fechaDevolucion() == null ? "" : libro.fechaDevolucion().toString()));
        }
        Path carpeta = archivo.toAbsolutePath().getParent();
        if (carpeta != null)
            Files.createDirectories(carpeta);
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }

    /**
     * Carga el catálogo desde un archivo. Si el archivo no existe, deja el catálogo
     * vacío.
     */
    public void cargar(Path archivo) throws IOException {
        Map<Integer, Libro> leidos = new LinkedHashMap<>();
        int maxId = 0;
        if (Files.exists(archivo)) {
            for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
                if (linea.isBlank())
                    continue;
                String[] c = linea.split(";", -1);
                if (c.length != 5)
                    throw new IOException("Línea con formato incorrecto: " + linea);
                try {
                    int id = Integer.parseInt(c[0]);
                    String prestatario = c[3].isEmpty() ? null : decodificar(c[3]);
                    LocalDate fecha = c[4].isEmpty() ? null : LocalDate.parse(c[4]);
                    leidos.put(id, new Libro(id, decodificar(c[1]), decodificar(c[2]), prestatario, fecha));
                    maxId = Math.max(maxId, id);
                } catch (NumberFormatException | DateTimeParseException ex) {
                    throw new IOException("Datos incorrectos en la línea: " + linea, ex);
                }
            }
        }
        libros.clear();
        libros.putAll(leidos);
        siguienteId = maxId + 1;
    }

    private static String codificar(String texto) {
        return texto == null ? "" : URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }

    private static String decodificar(String texto) {
        return URLDecoder.decode(texto, StandardCharsets.UTF_8);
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

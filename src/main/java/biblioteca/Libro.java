package biblioteca;

import java.time.LocalDate;

/** Modelo inmutable de un libro del catálogo. */
public record Libro(int id, String titulo, String autor, String prestatario, LocalDate fechaDevolucion) {
    public boolean disponible() {
        return prestatario == null;
    }
}

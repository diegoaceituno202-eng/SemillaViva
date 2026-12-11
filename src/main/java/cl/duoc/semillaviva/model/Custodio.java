package cl.duoc.semillaviva.model;

/** Entidad relacionada (C4): un custodio puede tener varias muestras. */
public record Custodio(String rut, String nombreCompleto, String comuna, String contacto) {
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}

package cl.duoc.semillaviva.model;

/** Comportamiento común (C3): muestras que pierden vigencia con el tiempo. */
public interface Caducable {
    /** @return true si la muestra sigue vigente a la fecha de hoy. */
    boolean verificarVigencia();
}

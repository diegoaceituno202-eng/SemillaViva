package cl.duoc.semillaviva.model;

import java.time.LocalDate;

/** Puntaje: cantidad x germinación/100 x factor de rareza. Vigente por 24 meses. */
public class Semilla extends MuestraBotanica {

    public static final String TIPO = "Semilla";
    private final int porcentajeGerminacion;
    private final boolean requiereEstratificacion;

    public Semilla(String codigo, String nombreComun, String especie, int cantidad, String temporada,
                   String rareza, Custodio custodio, int porcentajeGerminacion, boolean requiereEstratificacion) {
        super(codigo, nombreComun, especie, cantidad, temporada, rareza, custodio);
        if (porcentajeGerminacion < 1 || porcentajeGerminacion > 100) {
            throw new IllegalArgumentException("La germinación debe estar entre 1 y 100.");
        }
        this.porcentajeGerminacion = porcentajeGerminacion;
        this.requiereEstratificacion = requiereEstratificacion;
    }

    public int getPorcentajeGerminacion() { return porcentajeGerminacion; }
    public boolean isRequiereEstratificacion() { return requiereEstratificacion; }

    @Override public String getTipo() { return TIPO; }

    @Override public double calcularPuntaje() {
        return getCantidad() * porcentajeGerminacion / 100.0 * factorRareza();
    }

    @Override public boolean verificarVigencia() {
        return LocalDate.now().isBefore(getFechaRegistro().plusMonths(24));
    }
}

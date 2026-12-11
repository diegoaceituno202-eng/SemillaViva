package cl.duoc.semillaviva.model;

import java.time.LocalDate;

/** Puntaje: cantidad x largo/10 x factor de rareza. Vigente por 30 días. */
public class Esqueje extends MuestraBotanica {

    public static final String TIPO = "Esqueje";
    private final int largoCm;
    private final String sustratoRecomendado;

    public Esqueje(String codigo, String nombreComun, String especie, int cantidad, String temporada,
                   String rareza, Custodio custodio, int largoCm, String sustratoRecomendado) {
        super(codigo, nombreComun, especie, cantidad, temporada, rareza, custodio);
        if (largoCm < 3 || largoCm > 60) {
            throw new IllegalArgumentException("El largo debe estar entre 3 y 60 cm.");
        }
        this.largoCm = largoCm;
        this.sustratoRecomendado = obligatorio(sustratoRecomendado, "el sustrato");
    }

    public int getLargoCm() { return largoCm; }
    public String getSustratoRecomendado() { return sustratoRecomendado; }

    @Override public String getTipo() { return TIPO; }

    @Override public double calcularPuntaje() {
        return getCantidad() * largoCm / 10.0 * factorRareza();
    }

    @Override public boolean verificarVigencia() {
        return LocalDate.now().isBefore(getFechaRegistro().plusDays(30));
    }
}

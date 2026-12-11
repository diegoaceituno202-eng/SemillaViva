package cl.duoc.semillaviva.model;

/** Estado (C6): Catalogada -> Reservada -> Entregada -> Devuelta o Cerrada. */
public enum EstadoMuestra {
    CATALOGADA, RESERVADA, ENTREGADA, DEVUELTA, CERRADA;

    public boolean puedePasarA(EstadoMuestra nuevo) {
        return switch (this) {
            case CATALOGADA -> nuevo == RESERVADA;
            case RESERVADA -> nuevo == ENTREGADA;
            case ENTREGADA -> nuevo == DEVUELTA || nuevo == CERRADA;
            default -> false;
        };
    }
}

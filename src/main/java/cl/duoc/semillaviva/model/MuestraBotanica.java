package cl.duoc.semillaviva.model;

import java.time.LocalDate;

/** Elemento principal (C1). Los set rechazan datos inválidos con IllegalArgumentException. */
public abstract class MuestraBotanica implements Caducable {

    private int id;
    private String codigo, nombreComun, especie, temporadaSiembra, rareza;
    private int cantidad;
    private Custodio custodio;
    private EstadoMuestra estado = EstadoMuestra.CATALOGADA;
    private LocalDate fechaRegistro = LocalDate.now();

    protected MuestraBotanica(String codigo, String nombreComun, String especie, int cantidad,
                              String temporadaSiembra, String rareza, Custodio custodio) {
        setCodigo(codigo);
        setNombreComun(nombreComun);
        setEspecie(especie);
        setCantidad(cantidad);
        this.temporadaSiembra = obligatorio(temporadaSiembra, "la temporada de siembra");
        this.rareza = obligatorio(rareza, "la rareza");
        if (custodio == null) throw new IllegalArgumentException("Selecciona un custodio.");
        this.custodio = custodio;
    }

    protected static String obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Falta " + campo + ".");
        }
        return valor.trim();
    }

    /** Identificador único (C5): dos letras mayúsculas, guion y tres dígitos (SB-012). */
    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("[A-Z]{2}-[0-9]{3}")) {
            throw new IllegalArgumentException("El código debe tener el formato SB-012.");
        }
        this.codigo = codigo.trim();
    }

    public void setNombreComun(String v) { nombreComun = obligatorio(v, "el nombre común"); }
    public void setEspecie(String v) { especie = obligatorio(v, "la especie"); }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        this.cantidad = cantidad;
    }

    public void setEstado(EstadoMuestra estado) { this.estado = estado; }
    public void setFechaRegistro(LocalDate fecha) { this.fechaRegistro = fecha; }
    public void setId(int id) { this.id = id; }

    public int getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombreComun() { return nombreComun; }
    public String getEspecie() { return especie; }
    public int getCantidad() { return cantidad; }
    public String getTemporadaSiembra() { return temporadaSiembra; }
    public String getRareza() { return rareza; }
    public Custodio getCustodio() { return custodio; }
    public EstadoMuestra getEstado() { return estado; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }

    protected double factorRareza() {
        return switch (rareza) {
            case "Rara" -> 2.0;
            case "Poco común" -> 1.5;
            default -> 1.0;
        };
    }

    public abstract String getTipo();

    /** Valor calculado (C2). */
    public abstract double calcularPuntaje();
}

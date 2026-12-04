package dto;

import java.time.LocalDate;

/**
 * Renglón de la cartilla: una vacuna del catálogo aplicada (o por aplicar) a una mascota.
 */
public class AplicacionDTO {

    public static final String APLICADA = "Aplicada";
    public static final String PENDIENTE = "Pendiente";
    public static final String CANCELADA = "Cancelada";

    private int idAplicacion;
    private int idCartilla;
    private int idVacuna;
    private LocalDate fechaAplicacion;
    private String lote;
    private String estado;

    public AplicacionDTO() {
    }

    public AplicacionDTO(int idAplicacion, int idCartilla, int idVacuna, LocalDate fechaAplicacion,
            String lote, String estado) {
        this.idAplicacion = idAplicacion;
        this.idCartilla = idCartilla;
        this.idVacuna = idVacuna;
        this.fechaAplicacion = fechaAplicacion;
        this.lote = lote;
        this.estado = estado;
    }

    public int getIdAplicacion() {
        return idAplicacion;
    }

    public void setIdAplicacion(int idAplicacion) {
        this.idAplicacion = idAplicacion;
    }

    public int getIdCartilla() {
        return idCartilla;
    }

    public void setIdCartilla(int idCartilla) {
        this.idCartilla = idCartilla;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public void setIdVacuna(int idVacuna) {
        this.idVacuna = idVacuna;
    }

    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    public void setFechaAplicacion(LocalDate fechaAplicacion) {
        this.fechaAplicacion = fechaAplicacion;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

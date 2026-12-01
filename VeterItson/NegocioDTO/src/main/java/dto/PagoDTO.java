package dto;

import java.time.LocalDateTime;

/**
 * Cobro de una cita o de una vacuna aplicada (Stripe en modo prueba).
 * Tiene idCita o idAplicacion, nunca los dos.
 */
public class PagoDTO {

    public static final String CONCEPTO_CITA = "Cita";
    public static final String CONCEPTO_VACUNA = "Vacuna";

    public static final String PENDIENTE = "Pendiente";
    public static final String PAGADO = "Pagado";
    public static final String CANCELADO = "Cancelado";

    private int idPago;
    private String concepto;
    private Integer idCita;
    private Integer idAplicacion;
    private String descripcion;
    private double monto;
    private String moneda;
    private String estado;
    private String stripeSesionId;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaPago;

    public PagoDTO() {
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public Integer getIdCita() {
        return idCita;
    }

    public void setIdCita(Integer idCita) {
        this.idCita = idCita;
    }

    public Integer getIdAplicacion() {
        return idAplicacion;
    }

    public void setIdAplicacion(Integer idAplicacion) {
        this.idAplicacion = idAplicacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getStripeSesionId() {
        return stripeSesionId;
    }

    public void setStripeSesionId(String stripeSesionId) {
        this.stripeSesionId = stripeSesionId;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }
}

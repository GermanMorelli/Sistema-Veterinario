package com.mycompany.veteritson.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;



@Entity
@Table(name = "pago")
public class Pago {

    public static final String CONCEPTO_CITA = "Cita";
    public static final String CONCEPTO_VACUNA = "Vacuna";

    public static final String PENDIENTE = "Pendiente";
    public static final String PAGADO = "Pagado";
    public static final String CANCELADO = "Cancelado";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPago")
    private int idPago;

    @Column(name = "concepto")
    private String concepto;

    @Column(name = "idCita")
    private Integer idCita;

    @Column(name = "idAplicacion")
    private Integer idAplicacion;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "monto")
    private double monto;

    @Column(name = "moneda")
    private String moneda;

    @Column(name = "estado")
    private String estado;

    @Column(name = "stripeSesionId")
    private String stripeSesionId;

    @Column(name = "fechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fechaPago")
    private LocalDateTime fechaPago;

    public Pago() {
    }

    public Pago(String concepto, Integer idCita, Integer idAplicacion, String descripcion,
            double monto, String moneda) {
        this.concepto = concepto;
        this.idCita = idCita;
        this.idAplicacion = idAplicacion;
        this.descripcion = descripcion;
        this.monto = monto;
        this.moneda = moneda;
        this.estado = PENDIENTE;
        this.fechaCreacion = LocalDateTime.now();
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

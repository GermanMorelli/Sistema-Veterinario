package com.mycompany.veteritson.dao;

import com.mycompany.veteritson.entidades.Aplicacion;
import com.mycompany.veteritson.entidades.Cita;
import com.mycompany.veteritson.entidades.Pago;
import java.util.List;

public interface IPagoDao {
    Pago guardar(Pago pago);
    Pago actualizar(Pago pago);
    Pago buscarPorId(int id);
    Pago buscarPorCita(int idCita);
    Pago buscarPorAplicacion(int idAplicacion);
    Pago buscarPorSesion(String stripeSesionId);

    /** Guarda la cita y su pago en una sola transacción (o ninguno de los dos). */
    Pago registrarCitaPagada(Cita cita, Pago pago);

    /**
     * Guarda la vacuna aplicada y su pago en una sola transacción; si la aplicación
     * es "Aplicada" también descuenta una existencia del catálogo.
     */
    Pago registrarAplicacionPagada(Aplicacion aplicacion, Pago pago);
    List<Pago> listar();
}

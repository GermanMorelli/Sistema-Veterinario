package com.mycompany.veteritson.negocio;

import dto.AplicacionDTO;
import dto.CitaDTO;
import dto.CobroDTO;
import dto.PagoDTO;
import java.util.List;

/**
 * Cobros con Stripe (modo prueba). Regla: si el cliente no paga, no se registra nada.
 *
 * Flujo: iniciarCobro… (valida y abre Stripe Checkout) → consultarPagado (cada pocos segundos)
 * → confirmar… (solo si Stripe confirmó el pago: guarda el registro y su pago juntos).
 * Si el cobro se abandona, cancelarCobro cierra la sesión para que ya no se pueda pagar.
 */
public interface IPagoBO {

    /** Valida la cita (sin guardarla) y abre su cobro en Stripe con el precio del motivo. */
    CobroDTO iniciarCobroCita(CitaDTO cita);

    /** Valida la vacuna a aplicar (sin guardarla) y abre su cobro en Stripe con el precio del catálogo. */
    CobroDTO iniciarCobroAplicacion(AplicacionDTO aplicacion);

    /** Pregunta a Stripe si el cobro ya se pagó. No toca la base de datos (se puede usar en segundo plano). */
    boolean consultarPagado(CobroDTO cobro);

    /**
     * Cierra un cobro que se abandonó para que el cliente ya no pueda pagarlo.
     *
     * @return true si resultó que el cliente sí alcanzó a pagar (entonces hay que confirmar el registro)
     */
    boolean cancelarCobro(CobroDTO cobro);

    /**
     * Guarda la cita (como Confirmada) y su pago, solo si Stripe confirmó el pago.
     * Si no se puede guardar (por ejemplo, el horario ya se ocupó), reembolsa el pago.
     */
    CitaDTO confirmarCita(CobroDTO cobro, CitaDTO cita);

    /**
     * Guarda la vacuna aplicada y su pago (descontando existencias), solo si Stripe confirmó el pago.
     * Si no se puede guardar (por ejemplo, se agotó la vacuna), reembolsa el pago.
     */
    AplicacionDTO confirmarAplicacion(CobroDTO cobro, AplicacionDTO aplicacion);

    /** Historial de pagos. */
    List<PagoDTO> listar();

    /** Pago de una vacuna aplicada (null si no tiene). */
    PagoDTO buscarPorAplicacion(int idAplicacion);
}

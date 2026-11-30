package com.mycompany.veteritson.negocio;

import com.mycompany.veteritson.dao.ICartillaDao;
import com.mycompany.veteritson.dao.IMascotaDao;
import com.mycompany.veteritson.dao.IPagoDao;
import com.mycompany.veteritson.dao.IVacunaDao;
import com.mycompany.veteritson.entidades.Aplicacion;
import com.mycompany.veteritson.entidades.Cartilla;
import com.mycompany.veteritson.entidades.Cita;
import com.mycompany.veteritson.entidades.Mascota;
import com.mycompany.veteritson.entidades.Pago;
import com.mycompany.veteritson.entidades.Vacuna;
import dto.AplicacionDTO;
import dto.CitaDTO;
import dto.CobroDTO;
import dto.PagoDTO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Cobros con Stripe: primero se cobra y, solo si el pago se completa,
 * se guarda la cita o la vacuna aplicada junto con su pago.
 */
public class PagoBO implements IPagoBO {

    private static final String MONEDA = "mxn";
    private static final String CITA_CONFIRMADA = "Confirmada";

    private final IPagoDao pagoDao;
    private final ICitaBO citas;
    private final IAplicacionBO aplicaciones;
    private final IVacunaDao vacunaDao;
    private final ICartillaDao cartillaDao;
    private final IMascotaDao mascotaDao;
    private final IPasarelaPago pasarela;
    private final TablaPrecios precios;

    public PagoBO(IPagoDao pagoDao, ICitaBO citas, IAplicacionBO aplicaciones, IVacunaDao vacunaDao,
            ICartillaDao cartillaDao, IMascotaDao mascotaDao, IPasarelaPago pasarela, TablaPrecios precios) {
        this.pagoDao = Objects.requireNonNull(pagoDao, "La DAO de pagos es requerida.");
        this.citas = Objects.requireNonNull(citas, "El BO de citas es requerido.");
        this.aplicaciones = Objects.requireNonNull(aplicaciones, "El BO de aplicaciones es requerido.");
        this.vacunaDao = Objects.requireNonNull(vacunaDao, "La DAO de vacunas es requerida.");
        this.cartillaDao = Objects.requireNonNull(cartillaDao, "La DAO de cartillas es requerida.");
        this.mascotaDao = Objects.requireNonNull(mascotaDao, "La DAO de mascotas es requerida.");
        this.pasarela = Objects.requireNonNull(pasarela, "La pasarela de pago es requerida.");
        this.precios = Objects.requireNonNull(precios, "La tabla de precios es requerida.");
    }

    // ---------------------------------------------------------------- abrir cobro

    @Override
    public CobroDTO iniciarCobroCita(CitaDTO cita) {
        citas.validar(cita);
        String descripcion = "Cita " + cita.getMotivo() + " - " + nombreMascota(cita.getIdMascota());
        return abrirCobro(descripcion, precios.precioCita(cita.getMotivo()), "cita");
    }

    @Override
    public CobroDTO iniciarCobroAplicacion(AplicacionDTO aplicacion) {
        aplicaciones.validar(aplicacion);
        Vacuna vacuna = vacunaDao.buscarPorId(aplicacion.getIdVacuna());
        Cartilla cartilla = cartillaDao.buscarPorId(aplicacion.getIdCartilla());
        String descripcion = "Vacuna " + vacuna.getNombreComercial()
                + (cartilla == null ? "" : " - " + nombreMascota(cartilla.getIdMascota()));
        return abrirCobro(descripcion, vacuna.getPrecio(), "vacuna");
    }

    private CobroDTO abrirCobro(String descripcion, double monto, String tipo) {
        String texto = descripcion.length() <= 150 ? descripcion : descripcion.substring(0, 150);
        IPasarelaPago.SesionPago sesion = pasarela.crearSesion(
                texto, Math.round(monto * 100), MONEDA, tipo + "-" + System.currentTimeMillis());
        return new CobroDTO(sesion.id(), sesion.url(), texto, monto);
    }

    // ---------------------------------------------------------------- seguimiento

    @Override
    public boolean consultarPagado(CobroDTO cobro) {
        return cobro != null && cobro.getIdSesion() != null && pasarela.estaPagada(cobro.getIdSesion());
    }

    @Override
    public boolean cancelarCobro(CobroDTO cobro) {
        if (consultarPagado(cobro)) {
            return true;
        }
        try {
            pasarela.expirar(cobro.getIdSesion());
            return false;
        } catch (IllegalStateException e) {
            // Stripe no deja cerrar una sesión que se completó justo en este momento
            return consultarPagado(cobro);
        }
    }

    // ---------------------------------------------------------------- registrar lo pagado

    @Override
    public CitaDTO confirmarCita(CobroDTO cobro, CitaDTO datos) {
        exigirPagado(cobro);
        try {
            citas.validar(datos);
            Cita cita = Convertidor.aEntidad(datos);
            cita.setIdCita(0);
            cita.setEstado(CITA_CONFIRMADA);
            pagoDao.registrarCitaPagada(cita, pagoRecibido(Pago.CONCEPTO_CITA, cobro));
            return Convertidor.aDTO(cita);
        } catch (RuntimeException e) {
            throw reembolsar(cobro, e);
        }
    }

    @Override
    public AplicacionDTO confirmarAplicacion(CobroDTO cobro, AplicacionDTO datos) {
        exigirPagado(cobro);
        try {
            aplicaciones.validar(datos);
            Aplicacion aplicacion = Convertidor.aEntidad(datos);
            aplicacion.setIdAplicacion(0);
            pagoDao.registrarAplicacionPagada(aplicacion, pagoRecibido(Pago.CONCEPTO_VACUNA, cobro));
            return Convertidor.aDTO(aplicacion);
        } catch (RuntimeException e) {
            throw reembolsar(cobro, e);
        }
    }

    /** Solo se registra lo que Stripe confirma como pagado, y cada pago una sola vez. */
    private void exigirPagado(CobroDTO cobro) {
        if (cobro == null || cobro.getIdSesion() == null) {
            throw new IllegalArgumentException("No hay un cobro que confirmar.");
        }
        if (pagoDao.buscarPorSesion(cobro.getIdSesion()) != null) {
            throw new IllegalArgumentException("Este pago ya se registró.");
        }
        if (!pasarela.estaPagada(cobro.getIdSesion())) {
            throw new IllegalArgumentException("Stripe todavía no confirma el pago; no se registró nada.");
        }
    }

    private Pago pagoRecibido(String concepto, CobroDTO cobro) {
        Pago pago = new Pago(concepto, null, null, cobro.getDescripcion(), cobro.getMonto(), MONEDA);
        pago.setEstado(Pago.PAGADO);
        pago.setFechaPago(LocalDateTime.now());
        pago.setStripeSesionId(cobro.getIdSesion());
        return pago;
    }

    /** El cliente pagó pero no se pudo registrar: se le devuelve el dinero. */
    private RuntimeException reembolsar(CobroDTO cobro, RuntimeException error) {
        String motivo = motivo(error);
        try {
            pasarela.reembolsar(cobro.getIdSesion());
            return new IllegalStateException("No se pudo registrar: " + motivo
                    + "\nSe reembolsó el pago de " + cobro.getMonto() + " MXN al cliente.", error);
        } catch (RuntimeException fallaReembolso) {
            return new IllegalStateException("No se pudo registrar: " + motivo
                    + "\nTampoco se pudo reembolsar automáticamente; reembólsalo desde el dashboard de Stripe"
                    + " (sesión " + cobro.getIdSesion() + ").", error);
        }
    }

    private static String motivo(Throwable error) {
        if (error instanceof IllegalArgumentException) {
            return error.getMessage();
        }
        Throwable causa = error;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }
        String detalle = String.valueOf(causa.getMessage());
        if (detalle.contains("uq_cita_veterinario_horario")) {
            return "el veterinario ya tiene una cita en ese horario.";
        }
        return detalle;
    }

    // ---------------------------------------------------------------- consultas

    @Override
    public List<PagoDTO> listar() {
        return pagoDao.listar().stream().map(Convertidor::aDTO).toList();
    }

    @Override
    public PagoDTO buscarPorAplicacion(int idAplicacion) {
        return Convertidor.aDTO(pagoDao.buscarPorAplicacion(idAplicacion));
    }

    private String nombreMascota(int idMascota) {
        Mascota mascota = mascotaDao.buscarPorId(idMascota);
        return mascota == null ? "Mascota " + idMascota : mascota.getNombre();
    }
}

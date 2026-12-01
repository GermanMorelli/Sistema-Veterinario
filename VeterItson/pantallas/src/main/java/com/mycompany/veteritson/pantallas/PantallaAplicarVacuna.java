package com.mycompany.veteritson.pantallas;

import dto.AplicacionDTO;
import dto.CartillaDTO;
import dto.MascotaDTO;
import dto.CobroDTO;
import dto.VacunaDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import com.mycompany.veteritson.negocio.ICartillaBO;
import com.mycompany.veteritson.negocio.IPagoBO;
import java.time.LocalDate;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Aplica una vacuna del catálogo a una mascota. Primero se cobra con Stripe; solo si el cliente
 * paga queda en su cartilla, se descuenta una existencia del almacén y se guarda su pago.
 */
public class PantallaAplicarVacuna extends Pantalla {

    private final ComboBox<MascotaDTO> mascota;
    private final ComboBox<VacunaDTO> vacuna;
    private final DatePicker fechaAplicacion = new DatePicker(LocalDate.now());
    private final TextField lote = new TextField();
    private final ComboBox<String> estado = Componentes.seleccion(Catalogos.ESTADOS_VACUNA, texto -> texto, "Estado");

    /** @param mascotaElegida mascota ya seleccionada (desde su cartilla), o null para elegirla. */
    public PantallaAplicarVacuna(MascotaDTO mascotaElegida) {
        super("Aplicar vacuna");

        mascota = Componentes.seleccion(FabricaNegocio.mascotas().listar(),
                m -> m.getNombre() + " (ID: " + m.getIdMascota() + ")", "Mascota");
        if (mascotaElegida != null) {
            mascota.getItems().stream()
                    .filter(m -> m.getIdMascota() == mascotaElegida.getIdMascota())
                    .findFirst()
                    .ifPresent(mascota::setValue);
        }

        vacuna = Componentes.seleccion(FabricaNegocio.vacunas().listar(),
                v -> v.getNombreComercial() + " - " + v.getPresentacion()
                        + " (" + (v.getExistencias() == 0 ? "agotada" : v.getExistencias() + " disp.") + ") "
                        + Componentes.dinero(v.getPrecio()),
                "Vacuna del almacén");
        estado.setValue(AplicacionDTO.APLICADA);

        agregar(
                Componentes.formulario(
                        "Mascota:", mascota, "Vacuna:", vacuna,
                        "Fecha de aplicación:", fechaAplicacion, "Lote:", lote,
                        "Estado:", estado),
                new Label("Se cobra antes de registrar. Como \"Aplicada\" descuenta una dosis de las existencias;"
                        + " \"Pendiente\" es una dosis programada."),
                Componentes.botones(
                        Componentes.botonSecundario("Cancelar", this::regresar),
                        Componentes.botonPrincipal("Cobrar y registrar", this::registrar)));
    }

    private void registrar() {
        MascotaDTO elegida = mascota.getValue();
        if (elegida == null) {
            throw new IllegalArgumentException("Selecciona la mascota.");
        }
        if (vacuna.getValue() == null) {
            throw new IllegalArgumentException("Selecciona la vacuna del almacén.");
        }

        // Cada mascota tiene una cartilla; si por algún motivo no existe, se crea
        ICartillaBO cartillas = FabricaNegocio.cartillas();
        CartillaDTO cartilla = cartillas.buscarPorMascota(elegida.getIdMascota());
        if (cartilla == null) {
            cartilla = cartillas.registrar(new CartillaDTO(0, elegida.getIdMascota(), LocalDate.now()));
        }

        // Primero se cobra; la vacuna solo se registra (y se descuenta del almacén) si el cliente paga
        AplicacionDTO aplicacion = new AplicacionDTO(0,
                cartilla.getIdCartilla(), vacuna.getValue().getIdVacuna(), fechaAplicacion.getValue(),
                Componentes.valor(lote), estado.getValue());
        IPagoBO pagos = FabricaNegocio.pagos();
        CobroDTO cobro = pagos.iniciarCobroAplicacion(aplicacion);
        AplicacionDTO registrada = DialogoPago.cobrar(cobro, () -> pagos.confirmarAplicacion(cobro, aplicacion));
        if (registrada == null) {
            return; // no pagó: no se registra nada
        }

        Componentes.mostrarAviso("Pago de " + Componentes.dinero(cobro.getMonto()) + " recibido.\n"
                + vacuna.getValue().getNombreComercial() + " quedó en la cartilla de " + elegida.getNombre() + ".");
        Navegador.ir(() -> new PantallaCartilla(elegida));
    }

    private void regresar() {
        MascotaDTO elegida = mascota.getValue();
        if (elegida != null) {
            Navegador.ir(() -> new PantallaCartilla(elegida));
        } else {
            Navegador.irAInicio();
        }
    }
}

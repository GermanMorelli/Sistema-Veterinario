package com.mycompany.veteritson.pantallas;

import dto.AplicacionDTO;
import dto.CartillaDTO;
import dto.ClienteDTO;
import dto.MascotaDTO;
import dto.PagoDTO;
import dto.VacunaDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import com.mycompany.veteritson.negocio.IPagoBO;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Cartilla digital: datos de la mascota y las vacunas del almacén que se le han aplicado.
 */
public class PantallaCartilla extends Pantalla {

    public PantallaCartilla(MascotaDTO mascota) {
        super("Cartilla Digital");

        ClienteDTO dueno = FabricaNegocio.clientes().buscarPorId(mascota.getIdCliente());
        CartillaDTO cartilla = FabricaNegocio.cartillas().buscarPorMascota(mascota.getIdMascota());
        List<AplicacionDTO> aplicaciones = cartilla == null
                ? List.of()
                : FabricaNegocio.aplicaciones().listarPorCartilla(cartilla.getIdCartilla());
        Map<Integer, VacunaDTO> catalogo = FabricaNegocio.vacunas().listar().stream()
                .collect(Collectors.toMap(VacunaDTO::getIdVacuna, Function.identity()));

        VBox datos = new VBox(4,
                Componentes.texto(mascota.getNombre() + " (ID: " + mascota.getIdMascota() + ")", "subtitulo"),
                new Label(mascota.getEspecie() + " - " + mascota.getRaza()),
                dato("Sexo", mascota.getSexo()),
                dato("Peso", mascota.getPeso() + " kg"),
                dato("Dueño", dueno == null ? "-" : dueno.getNombre()),
                dato("Contacto", dueno == null ? "-" : dueno.getTelefono()));

        TableView<AplicacionDTO> tabla = new TableView<>();
        tabla.getColumns().add(columna("Fecha", aplicacion -> Catalogos.fecha(aplicacion.getFechaAplicacion())));
        tabla.getColumns().add(columna("Vacuna", aplicacion -> {
            VacunaDTO vacuna = catalogo.get(aplicacion.getIdVacuna());
            return vacuna == null ? "-" : vacuna.getNombreComercial();
        }));
        tabla.getColumns().add(columna("Lote", AplicacionDTO::getLote));
        tabla.getColumns().add(columna("Estado", AplicacionDTO::getEstado));
        IPagoBO pagos = FabricaNegocio.pagos();
        tabla.getColumns().add(columna("Pago", aplicacion -> {
            if (AplicacionDTO.CANCELADA.equals(aplicacion.getEstado())) {
                return "No aplica";
            }
            PagoDTO pago = pagos.buscarPorAplicacion(aplicacion.getIdAplicacion());
            return pago == null ? "Sin cobrar" : pago.getEstado() + " (" + Componentes.dinero(pago.getMonto()) + ")";
        }));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("Sin vacunas aplicadas"));

        // Las más recientes primero
        aplicaciones.stream()
                .sorted(Comparator.comparing(AplicacionDTO::getFechaAplicacion,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .forEach(tabla.getItems()::add);

        agregar(new HBox(15, Componentes.foto(80, mascota.getImagen()), datos),
                tabla,
                Componentes.botones(
                        Componentes.botonSecundario("Regresar", () -> Navegador.ir(PantallaListadoMascotas::new)),
                        Componentes.botonSecundario("Agendar cita", () -> Navegador.ir(() -> new PantallaSolicitudCita(mascota))),
                        Componentes.botonPrincipal("Aplicar vacuna", () -> Navegador.ir(() -> new PantallaAplicarVacuna(mascota)))));
    }

    /** Crea una columna que muestra el valor indicado de cada renglón. */
    private TableColumn<AplicacionDTO, String> columna(String titulo, Function<AplicacionDTO, String> valor) {
        TableColumn<AplicacionDTO, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(celda -> new SimpleStringProperty(valor.apply(celda.getValue())));
        return columna;
    }
}

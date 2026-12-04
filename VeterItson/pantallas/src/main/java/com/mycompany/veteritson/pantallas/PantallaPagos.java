package com.mycompany.veteritson.pantallas;

import dto.PagoDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

/**
 * Historial de transacciones: los pagos recibidos con Stripe al agendar citas y aplicar vacunas.
 * Es solo de consulta; los cobros se hacen en el momento de agendar o aplicar.
 */
public class PantallaPagos extends Pantalla {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");

    public PantallaPagos() {
        super("Pagos");

        List<PagoDTO> transacciones = FabricaNegocio.pagos().listar().stream()
                .filter(pago -> PagoDTO.PAGADO.equals(pago.getEstado()))
                .sorted(Comparator.comparing(PagoDTO::getFechaPago, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        double cobrado = transacciones.stream().mapToDouble(PagoDTO::getMonto).sum();

        TableView<PagoDTO> tabla = new TableView<>();
        tabla.getColumns().add(columna("Folio", 50, pago -> String.valueOf(pago.getIdPago())));
        tabla.getColumns().add(columna("Fecha", 110, pago ->
                pago.getFechaPago() == null ? "" : FORMATO_FECHA_HORA.format(pago.getFechaPago())));
        tabla.getColumns().add(columna("Concepto", 75, PagoDTO::getConcepto));
        tabla.getColumns().add(columna("Descripción", 220, PagoDTO::getDescripcion));
        tabla.getColumns().add(columna("Monto", 110, pago -> Componentes.dinero(pago.getMonto())));
        // La referencia completa de Stripe es muy larga; se muestra el inicio, suficiente para buscarla en el dashboard
        tabla.getColumns().add(columna("Referencia Stripe", 150, pago -> referencia(pago.getStripeSesionId())));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("Aún no hay pagos recibidos"));
        tabla.getItems().setAll(transacciones);

        agregar(
                new HBox(15,
                        Componentes.resumen("Total cobrado", Componentes.dinero(cobrado)),
                        Componentes.resumen("Transacciones", String.valueOf(transacciones.size()))),
                tabla);
    }

    private static String referencia(String idSesion) {
        if (idSesion == null) {
            return "";
        }
        return idSesion.length() <= 22 ? idSesion : idSesion.substring(0, 22) + "…";
    }

    private TableColumn<PagoDTO, String> columna(String titulo, double anchoMinimo, Function<PagoDTO, String> valor) {
        TableColumn<PagoDTO, String> columna = new TableColumn<>(titulo);
        columna.setMinWidth(anchoMinimo);
        columna.setCellValueFactory(celda -> new SimpleStringProperty(valor.apply(celda.getValue())));
        return columna;
    }
}

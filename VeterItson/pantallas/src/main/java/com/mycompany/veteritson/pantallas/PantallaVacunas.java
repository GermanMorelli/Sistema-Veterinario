package com.mycompany.veteritson.pantallas;

import dto.VacunaDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Catálogo de vacunas del almacén, con buscador. Desde aquí se registran y editan.
 */
public class PantallaVacunas extends Pantalla {

    private final TableView<VacunaDTO> tabla = new TableView<>();

    public PantallaVacunas() {
        super("Vacunas");

        FilteredList<VacunaDTO> vacunas = new FilteredList<>(
                FXCollections.observableArrayList(FabricaNegocio.vacunas().listar()));

        TextField buscador = new TextField();
        buscador.setPromptText("Buscar por nombre comercial, fabricante o registro sanitario");
        buscador.textProperty().addListener((propiedad, anterior, texto) -> {
            String filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
            vacunas.setPredicate(vacuna -> filtro.isEmpty()
                    || contiene(vacuna.getNombreComercial(), filtro)
                    || contiene(vacuna.getFabricante(), filtro)
                    || contiene(vacuna.getRegistroSanitario(), filtro));
        });

        tabla.getColumns().add(columna("Nombre comercial", VacunaDTO::getNombreComercial));
        tabla.getColumns().add(columna("Fabricante", VacunaDTO::getFabricante));
        tabla.getColumns().add(columna("Registro sanitario", VacunaDTO::getRegistroSanitario));
        tabla.getColumns().add(columna("Presentación", VacunaDTO::getPresentacion));
        tabla.getColumns().add(columna("Existencias", vacuna -> vacuna.getExistencias() == 0
                ? "0 (agotada)" : String.valueOf(vacuna.getExistencias())));
        tabla.getColumns().add(columna("Precio", vacuna -> Componentes.dinero(vacuna.getPrecio())));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("No hay vacunas que coincidan"));
        tabla.setItems(vacunas);

        agregar(buscador, tabla,
                Componentes.botones(
                        Componentes.botonSecundario("Editar seleccionada", this::editar),
                        Componentes.botonPrincipal("Registrar vacuna", () -> Navegador.ir(() -> new PantallaRegistroVacuna(null)))));
    }

    private void editar() {
        VacunaDTO vacuna = tabla.getSelectionModel().getSelectedItem();
        if (vacuna == null) {
            throw new IllegalArgumentException("Selecciona en la tabla la vacuna que quieres editar.");
        }
        Navegador.ir(() -> new PantallaRegistroVacuna(vacuna));
    }

    private static boolean contiene(String texto, String filtro) {
        return texto != null && texto.toLowerCase(Locale.ROOT).contains(filtro);
    }

    private TableColumn<VacunaDTO, String> columna(String titulo, Function<VacunaDTO, String> valor) {
        TableColumn<VacunaDTO, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(celda -> new SimpleStringProperty(valor.apply(celda.getValue())));
        return columna;
    }
}

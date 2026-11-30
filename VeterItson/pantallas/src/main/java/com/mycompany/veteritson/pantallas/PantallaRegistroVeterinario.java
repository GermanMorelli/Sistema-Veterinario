package com.mycompany.veteritson.pantallas;

import dto.VeterinarioDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

/**
 * Formulario para registrar un veterinario y sus días de trabajo,
 * con la lista del personal ya registrado.
 */
public class PantallaRegistroVeterinario extends Pantalla {

    private final TextField nombre = new TextField();
    private final TextField telefono = new TextField();
    private final TextField correo = new TextField();
    private final TextField cedula = new TextField();
    private final List<CheckBox> dias = new ArrayList<>();

    public PantallaRegistroVeterinario() {
        super("Registro de Veterinario");

        // Una casilla por cada día de atención
        FlowPane diasTrabajo = new FlowPane(15, 8);
        for (String dia : Catalogos.DIAS) {
            CheckBox casilla = new CheckBox(dia);
            dias.add(casilla);
            diasTrabajo.getChildren().add(casilla);
        }

        ListView<VeterinarioDTO> personal = new ListView<>();
        personal.getItems().setAll(FabricaNegocio.veterinarios().listar());
        personal.setPlaceholder(new Label("Aún no hay veterinarios registrados"));
        personal.setPrefHeight(150);
        Componentes.mostrarComo(personal, veterinario -> veterinario.getNombre()
                + " - Cédula " + veterinario.getCedula()
                + " - " + String.join(", ", veterinario.getDiasDisponible()));

        agregar(
                Componentes.formulario(
                        "Nombre completo:", nombre, "Teléfono:", telefono,
                        "Correo:", correo, "Cédula:", cedula),
                Componentes.texto("Días disponibles", "subtitulo"),
                diasTrabajo,
                Componentes.botonesRegistro(this::registrar),
                Componentes.texto("Personal registrado", "subtitulo"),
                personal);
    }

    private void registrar() {
        List<String> diasElegidos = new ArrayList<>();
        for (CheckBox casilla : dias) {
            if (casilla.isSelected()) {
                diasElegidos.add(casilla.getText());
            }
        }

        VeterinarioDTO nuevo = new VeterinarioDTO(0,
                Componentes.valor(nombre), Componentes.valor(telefono), Componentes.valor(correo),
                Componentes.valor(cedula));
        nuevo.setDiasDisponible(diasElegidos);
        VeterinarioDTO veterinario = FabricaNegocio.veterinarios().registrar(nuevo);

        Componentes.mostrarAviso("Se registró a " + veterinario.getNombre() + ".");
        Navegador.ir(PantallaRegistroVeterinario::new);
    }
}

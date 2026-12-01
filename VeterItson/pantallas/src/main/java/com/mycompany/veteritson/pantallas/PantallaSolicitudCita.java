package com.mycompany.veteritson.pantallas;

import dto.CitaDTO;
import dto.ClienteDTO;
import dto.MascotaDTO;
import dto.CobroDTO;
import dto.VeterinarioDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import com.mycompany.veteritson.negocio.IPagoBO;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Formulario para agendar una cita: busca la mascota y elige fecha, hora,
 * veterinario disponible ese día y motivo.
 */
public class PantallaSolicitudCita extends Pantalla {

    private final List<MascotaDTO> mascotas;
    private final Map<Integer, ClienteDTO> clientes;
    private final List<VeterinarioDTO> veterinarios;

    private final ListView<MascotaDTO> resultados = new ListView<>();
    private final VBox datosMascota = new VBox(4, new Label("Busca y selecciona una mascota"));
    private final StackPane foto = Componentes.foto(80, null);
    private final DatePicker fecha = new DatePicker();
    private final ComboBox<LocalTime> hora = Componentes.seleccion(Catalogos.HORAS, Catalogos::hora, "Hora");
    private final ComboBox<VeterinarioDTO> veterinario =
            Componentes.seleccion(List.of(), VeterinarioDTO::getNombre, "Veterinario");
    private final ComboBox<String> motivo = Componentes.seleccion(Catalogos.MOTIVOS, texto -> texto, "Motivo");

    /** @param mascotaElegida mascota ya seleccionada (desde su cartilla), o null para buscarla. */
    public PantallaSolicitudCita(MascotaDTO mascotaElegida) {
        super("Solicitud de Cita");

        mascotas = FabricaNegocio.mascotas().listar();
        clientes = FabricaNegocio.clientes().listar().stream()
                .collect(Collectors.toMap(ClienteDTO::getIdCliente, Function.identity()));
        veterinarios = FabricaNegocio.veterinarios().listar();

        TextField buscador = new TextField();
        buscador.setPromptText("Mascota o dueño (ID o nombre)");
        buscador.textProperty().addListener((propiedad, anterior, texto) -> buscar(texto));

        resultados.setPrefHeight(110);
        resultados.setPlaceholder(new Label("Sin coincidencias"));
        Componentes.mostrarComo(resultados, mascota -> mascota.getNombre()
                + " (ID: " + mascota.getIdMascota() + ") - Dueño: " + nombreDueno(mascota));
        resultados.getSelectionModel().selectedItemProperty()
                .addListener((propiedad, anterior, elegida) -> mostrarMascota(elegida));
        buscar("");

        HBox resultado = new HBox(15, datosMascota, foto);
        resultado.getStyleClass().add("resumen");

        // Solo se pueden elegir fechas de hoy en adelante
        fecha.setPromptText("Fecha");
        fecha.setDayCellFactory(selector -> new DateCell() {
            @Override
            public void updateItem(LocalDate dia, boolean vacio) {
                super.updateItem(dia, vacio);
                setDisable(vacio || dia.isBefore(LocalDate.now()));
            }
        });
        fecha.valueProperty().addListener((propiedad, anterior, elegida) -> actualizarVeterinarios(elegida));

        if (mascotaElegida != null) {
            resultados.getItems().stream()
                    .filter(m -> m.getIdMascota() == mascotaElegida.getIdMascota())
                    .findFirst()
                    .ifPresent(resultados.getSelectionModel()::select);
        }

        agregar(buscador, resultados, resultado,
                new HBox(10, fecha, hora, veterinario, motivo),
                Componentes.botones(
                        Componentes.botonSecundario("Cancelar", Navegador::irAInicio),
                        Componentes.botonPrincipal("Cobrar y agendar", this::registrar)));
    }

    /** Filtra las mascotas por ID, nombre de la mascota o nombre del dueño. */
    private void buscar(String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        resultados.getItems().setAll(mascotas.stream()
                .filter(mascota -> filtro.isEmpty()
                        || String.valueOf(mascota.getIdMascota()).equals(filtro)
                        || mascota.getNombre().toLowerCase(Locale.ROOT).contains(filtro)
                        || nombreDueno(mascota).toLowerCase(Locale.ROOT).contains(filtro))
                .toList());
    }

    private void mostrarMascota(MascotaDTO mascota) {
        if (mascota == null) {
            return;
        }
        ClienteDTO dueno = clientes.get(mascota.getIdCliente());
        datosMascota.getChildren().setAll(
                dato("Mascota", mascota.getNombre()),
                dato("Especie", mascota.getEspecie()),
                dato("ID", mascota.getIdMascota()),
                dato("Dueño", nombreDueno(mascota)),
                dato("Contacto", dueno == null ? "-" : dueno.getTelefono()));
        Componentes.ponerFoto(foto, mascota.getImagen());
    }

    /** Deja en la lista solo a los veterinarios que trabajan el día elegido. */
    private void actualizarVeterinarios(LocalDate dia) {
        veterinario.getItems().setAll(dia == null ? List.of() : veterinarios.stream()
                .filter(v -> v.getDiasDisponible().contains(Catalogos.dia(dia)))
                .toList());
        veterinario.setPromptText(dia != null && veterinario.getItems().isEmpty()
                ? "Nadie disponible ese día" : "Veterinario");
    }

    private void registrar() {
        MascotaDTO mascota = resultados.getSelectionModel().getSelectedItem();
        if (mascota == null) {
            throw new IllegalArgumentException("Selecciona la mascota para la cita.");
        }
        if (fecha.getValue() == null || hora.getValue() == null) {
            throw new IllegalArgumentException("Elige la fecha y la hora de la cita.");
        }
        if (fecha.getValue().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la cita no puede ser anterior a hoy.");
        }
        if (veterinario.getValue() == null) {
            throw new IllegalArgumentException("Elige un veterinario disponible ese día.");
        }
        if (motivo.getValue() == null) {
            throw new IllegalArgumentException("Elige el motivo de la cita.");
        }

        VeterinarioDTO elegido = veterinario.getValue();
        boolean ocupado = FabricaNegocio.citas()
                .listarPorVeterinario(elegido.getIdVeterinario(), fecha.getValue()).stream()
                .anyMatch(cita -> hora.getValue().equals(cita.getHora()));
        if (ocupado) {
            throw new IllegalArgumentException(elegido.getNombre() + " ya tiene una cita el "
                    + Catalogos.fecha(fecha.getValue()) + " a las " + Catalogos.hora(hora.getValue()) + ".");
        }

        // Primero se cobra; la cita solo se guarda si el cliente paga
        CitaDTO cita = new CitaDTO(0,
                mascota.getIdCliente(), mascota.getIdMascota(), elegido.getIdVeterinario(),
                fecha.getValue(), hora.getValue(), motivo.getValue(), Catalogos.CITA_CONFIRMADA);
        IPagoBO pagos = FabricaNegocio.pagos();
        CobroDTO cobro = pagos.iniciarCobroCita(cita);
        CitaDTO agendada = DialogoPago.cobrar(cobro, () -> pagos.confirmarCita(cobro, cita));
        if (agendada == null) {
            return; // no pagó: no se agenda nada y el formulario se queda como estaba
        }

        Componentes.mostrarAviso("Pago de " + Componentes.dinero(cobro.getMonto()) + " recibido.\n"
                + "Cita agendada para " + mascota.getNombre() + " el " + Catalogos.fecha(fecha.getValue())
                + " a las " + Catalogos.hora(hora.getValue()) + ".");
        Navegador.irAInicio();
    }

    private String nombreDueno(MascotaDTO mascota) {
        ClienteDTO dueno = clientes.get(mascota.getIdCliente());
        return dueno == null ? "-" : dueno.getNombre();
    }
}

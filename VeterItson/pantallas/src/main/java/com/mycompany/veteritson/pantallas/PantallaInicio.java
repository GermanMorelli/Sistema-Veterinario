package com.mycompany.veteritson.pantallas;

import dto.CitaDTO;
import dto.ClienteDTO;
import dto.MascotaDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Pantalla principal: resumen del día, accesos rápidos y agenda de la semana.
 */
public class PantallaInicio extends Pantalla {

    private final List<CitaDTO> citas;
    private final Map<Integer, MascotaDTO> mascotas;
    private final Map<Integer, ClienteDTO> clientes;

    public PantallaInicio() {
        super("Inicio");

        citas = FabricaNegocio.citas().listar();
        mascotas = FabricaNegocio.mascotas().listar().stream()
                .collect(Collectors.toMap(MascotaDTO::getIdMascota, Function.identity()));
        clientes = FabricaNegocio.clientes().listar().stream()
                .collect(Collectors.toMap(ClienteDTO::getIdCliente, Function.identity()));

        LocalDate hoy = LocalDate.now();
        long citasHoy = citas.stream().filter(cita -> hoy.equals(cita.getFecha())).count();

        VBox accesos = new VBox(8,
                Componentes.botonSecundario("Registrar Veterinario", () -> Navegador.ir(PantallaRegistroVeterinario::new)),
                Componentes.botonSecundario("Registrar Mascota", () -> Navegador.ir(PantallaRegistroMascota::new)),
                Componentes.botonSecundario("Agendar Cita", () -> Navegador.ir(() -> new PantallaSolicitudCita(null))),
                Componentes.botonSecundario("Registrar Vacuna", () -> Navegador.ir(() -> new PantallaRegistroVacuna(null))));
        accesos.setAlignment(Pos.TOP_RIGHT);

        // Espacio flexible que empuja los accesos a la derecha
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);

        HBox parteSuperior = new HBox(15,
                Componentes.resumen("Citas de Hoy", String.valueOf(citasHoy)),
                Componentes.resumen("Mascotas registradas", String.valueOf(mascotas.size())),
                espacio,
                accesos);

        agregar(parteSuperior, Componentes.texto("Agenda de la semana", "subtitulo"), crearAgenda(hoy));
    }

    /** Tabla de la semana actual: horas en filas y días (lunes a sábado) en columnas. */
    private GridPane crearAgenda(LocalDate hoy) {
        GridPane agenda = new GridPane();
        agenda.getStyleClass().add("agenda");
        LocalDate lunes = hoy.with(DayOfWeek.MONDAY);

        // Encabezados
        agenda.add(celda("Hora"), 0, 0);
        for (int d = 0; d < Catalogos.DIAS.size(); d++) {
            LocalDate fecha = lunes.plusDays(d);
            agenda.add(celda(Catalogos.DIAS.get(d) + " " + Catalogos.fecha(fecha)), d + 1, 0);
        }

        // Una fila por hora con las citas de cada día
        for (int h = 0; h < Catalogos.HORAS.size(); h++) {
            LocalTime hora = Catalogos.HORAS.get(h);
            agenda.add(celda(Catalogos.hora(hora)), 0, h + 1);
            for (int d = 0; d < Catalogos.DIAS.size(); d++) {
                Label celda = celda(buscarCitas(lunes.plusDays(d), hora));
                if (!celda.getText().isEmpty()) {
                    celda.getStyleClass().add("cita");
                }
                agenda.add(celda, d + 1, h + 1);
            }
        }
        return agenda;
    }

    /** Devuelve "Mascota - Dueño" de las citas en esa fecha y hora, o vacío si no hay. */
    private String buscarCitas(LocalDate fecha, LocalTime hora) {
        return citas.stream()
                .filter(cita -> fecha.equals(cita.getFecha())
                        && cita.getHora() != null
                        && cita.getHora().getHour() == hora.getHour())
                .map(this::descripcion)
                .collect(Collectors.joining("\n"));
    }

    private String descripcion(CitaDTO cita) {
        MascotaDTO mascota = mascotas.get(cita.getIdMascota());
        ClienteDTO cliente = clientes.get(cita.getIdCliente());
        return (mascota == null ? "Mascota " + cita.getIdMascota() : mascota.getNombre())
                + " - " + (cliente == null ? "" : cliente.getNombre());
    }

    /** Celda de la agenda con borde. */
    private Label celda(String texto) {
        Label celda = Componentes.texto(texto, "celda");
        celda.setMaxWidth(Double.MAX_VALUE);
        celda.setMaxHeight(Double.MAX_VALUE);
        return celda;
    }
}

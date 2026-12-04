package com.mycompany.veteritson.pantallas;

import dto.ClienteDTO;
import dto.MascotaDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

/**
 * Lista de mascotas registradas. Al elegir una se abre su cartilla.
 */
public class PantallaListadoMascotas extends Pantalla {

    public PantallaListadoMascotas() {
        super("Listado de mascotas");

        Map<Integer, ClienteDTO> clientes = FabricaNegocio.clientes().listar().stream()
                .collect(Collectors.toMap(ClienteDTO::getIdCliente, Function.identity()));

        ListView<MascotaDTO> lista = new ListView<>();
        lista.getItems().setAll(FabricaNegocio.mascotas().listar());
        lista.setPlaceholder(new Label("Aún no hay mascotas registradas"));
        Componentes.mostrarComo(lista, mascota -> {
            ClienteDTO dueno = clientes.get(mascota.getIdCliente());
            return mascota.getNombre() + " (ID: " + mascota.getIdMascota() + ") - " + mascota.getEspecie()
                    + (dueno == null ? "" : " - Dueño: " + dueno.getNombre());
        });

        // Abre la cartilla de la mascota seleccionada
        lista.getSelectionModel().selectedItemProperty().addListener((propiedad, anterior, elegida) -> {
            if (elegida != null) {
                Navegador.ir(() -> new PantallaCartilla(elegida));
            }
        });

        agregar(new Label("Selecciona una mascota para ver su cartilla"), lista,
                Componentes.botones(
                        Componentes.botonSecundario("Cerrar", Navegador::irAInicio),
                        Componentes.botonPrincipal("Registrar mascota", () -> Navegador.ir(PantallaRegistroMascota::new))));
    }
}

package com.mycompany.veteritson.pantallas;

import dto.VacunaDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import javafx.scene.control.TextField;

/**
 * Formulario para registrar una vacuna nueva en el catálogo del almacén,
 * o editar una existente (por ejemplo, para agregar existencias).
 */
public class PantallaRegistroVacuna extends Pantalla {

    private final VacunaDTO existente;
    private final TextField nombreComercial = new TextField();
    private final TextField fabricante = new TextField();
    private final TextField registroSanitario = new TextField();
    private final TextField presentacion = new TextField();
    private final TextField existencias = new TextField("0");
    private final TextField precio = new TextField();

    /** @param existente vacuna a editar, o null para registrar una nueva. */
    public PantallaRegistroVacuna(VacunaDTO existente) {
        super(existente == null ? "Registrar nueva vacuna" : "Editar vacuna");
        this.existente = existente;

        presentacion.setPromptText("Ej. Frasco 1 dosis (1 ml)");
        if (existente != null) {
            nombreComercial.setText(existente.getNombreComercial());
            fabricante.setText(existente.getFabricante());
            registroSanitario.setText(existente.getRegistroSanitario());
            presentacion.setText(existente.getPresentacion());
            existencias.setText(String.valueOf(existente.getExistencias()));
            precio.setText(String.valueOf(existente.getPrecio()));
        }

        agregar(
                Componentes.formulario(
                        "Nombre comercial:", nombreComercial, "Nombre del fabricante:", fabricante,
                        "Registro sanitario:", registroSanitario, "Presentación:", presentacion,
                        "Existencias (dosis):", existencias, "Precio (MXN):", precio),
                Componentes.botones(
                        Componentes.botonSecundario("Cancelar", () -> Navegador.ir(PantallaVacunas::new)),
                        Componentes.botonPrincipal(existente == null ? "Registrar" : "Guardar", this::guardar)));
    }

    private void guardar() {
        VacunaDTO vacuna = existente == null ? new VacunaDTO() : existente;
        vacuna.setNombreComercial(Componentes.valor(nombreComercial));
        vacuna.setFabricante(Componentes.valor(fabricante));
        vacuna.setRegistroSanitario(Componentes.valor(registroSanitario));
        vacuna.setPresentacion(Componentes.valor(presentacion));
        vacuna.setExistencias(leerExistencias());
        vacuna.setPrecio(leerPrecio());

        if (existente == null) {
            FabricaNegocio.vacunas().registrar(vacuna);
            Componentes.mostrarAviso(vacuna.getNombreComercial() + " quedó registrada en el almacén.");
        } else {
            FabricaNegocio.vacunas().actualizar(vacuna);
            Componentes.mostrarAviso("Se guardaron los cambios de " + vacuna.getNombreComercial() + ".");
        }
        Navegador.ir(PantallaVacunas::new);
    }

    private int leerExistencias() {
        try {
            return Integer.parseInt(Componentes.valor(existencias));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Las existencias deben ser un número entero, por ejemplo 20.");
        }
    }

    private double leerPrecio() {
        try {
            return Double.parseDouble(Componentes.valor(precio).replace(",", "").replace("$", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio debe ser un número, por ejemplo 450.");
        }
    }
}

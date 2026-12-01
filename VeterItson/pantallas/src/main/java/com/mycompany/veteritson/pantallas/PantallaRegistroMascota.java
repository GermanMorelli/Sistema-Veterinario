package com.mycompany.veteritson.pantallas;

import dto.CartillaDTO;
import dto.ClienteDTO;
import dto.MascotaDTO;
import com.mycompany.veteritson.negocio.FabricaNegocio;
import com.mycompany.veteritson.negocio.IClienteBO;
import java.io.File;
import java.time.LocalDate;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

/**
 * Formulario para registrar una mascota nueva junto con su dueño.
 * Si ya existe un dueño con el mismo teléfono, se reutiliza.
 * Al registrar la mascota se le crea su cartilla.
 */
public class PantallaRegistroMascota extends Pantalla {

    private final TextField nombre = new TextField();
    private final TextField especie = new TextField();
    private final TextField raza = new TextField();
    private final ComboBox<String> sexo = Componentes.seleccion(Catalogos.SEXOS, texto -> texto, "Sexo");
    private final TextField peso = new TextField();
    private final TextField nombreDueno = new TextField();
    private final TextField telefono = new TextField();
    private final TextField correo = new TextField();
    private final StackPane foto = Componentes.foto(100, null);
    private String rutaImagen;

    public PantallaRegistroMascota() {
        super("Registro de Mascota");

        HBox fotoMascota = new HBox(10, foto, Componentes.botonSecundario("Subir nueva imagen", this::elegirImagen));
        fotoMascota.setAlignment(Pos.BOTTOM_LEFT);

        agregar(
                Componentes.formulario(
                        "Nombre:", nombre, "Especie:", especie,
                        "Raza:", raza, "Sexo:", sexo,
                        "Peso (kg):", peso),
                Componentes.texto("Dueño", "subtitulo"),
                Componentes.formulario(
                        "Nombre:", nombreDueno, "Teléfono:", telefono,
                        "Correo:", correo),
                fotoMascota,
                Componentes.botonesRegistro(this::registrar));
    }

    private void elegirImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Foto de la mascota");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File archivo = selector.showOpenDialog(getScene().getWindow());
        if (archivo != null) {
            rutaImagen = archivo.getAbsolutePath();
            Componentes.ponerFoto(foto, rutaImagen);
        }
    }

    private void registrar() {
        // Se revisan los datos de la mascota antes de crear al dueño,
        // para no dejar dueños sin mascota si el formulario está incompleto.
        requerido(nombre, "El nombre de la mascota es obligatorio.");
        requerido(especie, "La especie de la mascota es obligatoria.");
        requerido(raza, "La raza de la mascota es obligatoria.");
        if (sexo.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el sexo de la mascota.");
        }
        double pesoKg = leerPeso();

        ClienteDTO dueno = buscarORegistrarDueno();
        MascotaDTO mascota = FabricaNegocio.mascotas().registrar(new MascotaDTO(0, 
                dueno.getIdCliente(), Componentes.valor(nombre), Componentes.valor(especie),
                Componentes.valor(raza), sexo.getValue(), pesoKg, rutaImagen));
        FabricaNegocio.cartillas().registrar(new CartillaDTO(0, mascota.getIdMascota(), LocalDate.now()));

        Componentes.mostrarAviso(mascota.getNombre() + " quedó registrada con el ID " + mascota.getIdMascota() + ".");
        Navegador.ir(() -> new PantallaCartilla(mascota));
    }

    private ClienteDTO buscarORegistrarDueno() {
        IClienteBO clientes = FabricaNegocio.clientes();
        String tel = Componentes.valor(telefono);
        return clientes.listar().stream()
                .filter(cliente -> tel.equals(cliente.getTelefono()))
                .findFirst()
                .orElseGet(() -> clientes.registrar(new ClienteDTO(0, 
                        Componentes.valor(nombreDueno), tel, Componentes.valor(correo))));
    }

    private double leerPeso() {
        try {
            return Double.parseDouble(Componentes.valor(peso).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El peso debe ser un número, por ejemplo 4.5");
        }
    }

    private static void requerido(TextField campo, String mensaje) {
        if (Componentes.valor(campo).isEmpty()) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}

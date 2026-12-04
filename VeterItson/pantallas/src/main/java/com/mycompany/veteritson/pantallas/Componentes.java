package com.mycompany.veteritson.pantallas;

import java.io.File;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.Locale;
import java.util.function.Function;
import javafx.application.HostServices;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Elementos visuales y utilidades que se repiten en varias pantallas.
 */
public final class Componentes {

    private Componentes() {
    }

    /** Crea una etiqueta con un estilo del archivo CSS. */
    public static Label texto(String texto, String estilo) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add(estilo);
        return etiqueta;
    }

    /** Botón morado para la acción principal. */
    public static Button botonPrincipal(String texto, Runnable accion) {
        return boton(texto, "boton-principal", accion);
    }

    /** Botón claro para acciones secundarias. */
    public static Button botonSecundario(String texto, Runnable accion) {
        return boton(texto, "boton-secundario", accion);
    }

    private static Button boton(String texto, String estilo, Runnable accion) {
        Button boton = new Button(texto);
        boton.getStyleClass().add(estilo);
        boton.setOnAction(evento -> ejecutar(accion));
        return boton;
    }

    /** Recuadro con un título y un valor grande (totales del resumen). */
    public static VBox resumen(String titulo, String valor) {
        VBox recuadro = new VBox(5, new Label(titulo), texto(valor, "total"));
        recuadro.getStyleClass().add("resumen");
        recuadro.setMaxHeight(Region.USE_PREF_SIZE);
        return recuadro;
    }

    /** Botones alineados a la derecha. */
    public static HBox botones(Node... botones) {
        HBox caja = new HBox(10, botones);
        caja.setAlignment(Pos.CENTER_RIGHT);
        return caja;
    }

    /** Botones Cancelar (regresa al inicio) y Registrar (ejecuta la acción indicada). */
    public static HBox botonesRegistro(Runnable registrar) {
        return botones(
                botonSecundario("Cancelar", Navegador::irAInicio),
                botonPrincipal("Registrar", registrar));
    }

    /**
     * Formulario de dos columnas. Recibe pares etiqueta/control:
     * formulario("Nombre:", campoNombre, "Peso:", campoPeso, ...)
     */
    public static GridPane formulario(Object... etiquetasYControles) {
        GridPane rejilla = new GridPane();
        rejilla.setHgap(10);
        rejilla.setVgap(10);
        for (int i = 0; i < etiquetasYControles.length / 2; i++) {
            int columna = (i % 2) * 2; // 0 = izquierda, 2 = derecha
            int fila = i / 2;
            Label etiqueta = new Label((String) etiquetasYControles[i * 2]);
            etiqueta.setMinWidth(Region.USE_PREF_SIZE); // que la etiqueta nunca se corte con "..."
            rejilla.add(etiqueta, columna, fila);
            rejilla.add((Node) etiquetasYControles[i * 2 + 1], columna + 1, fila);
        }
        return rejilla;
    }

    /** Lista desplegable que muestra cada elemento con el texto indicado. */
    public static <T> ComboBox<T> seleccion(Collection<T> elementos, Function<T, String> texto, String aviso) {
        ComboBox<T> combo = new ComboBox<>();
        combo.getItems().setAll(elementos);
        combo.setPromptText(aviso);
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(T elemento) {
                return elemento == null ? "" : texto.apply(elemento);
            }

            @Override
            public T fromString(String cadena) {
                return null;
            }
        });
        return combo;
    }

    /** Hace que una lista muestre cada elemento con el texto indicado. */
    public static <T> void mostrarComo(ListView<T> lista, Function<T, String> texto) {
        lista.setCellFactory(vista -> new ListCell<>() {
            @Override
            protected void updateItem(T elemento, boolean vacio) {
                super.updateItem(elemento, vacio);
                setText(vacio || elemento == null ? null : texto.apply(elemento));
            }
        });
    }

    /** Texto de una caja, sin espacios al inicio ni al final. */
    public static String valor(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    /** Recuadro con la foto indicada, o gris si no hay foto. */
    public static StackPane foto(double tamano, String ruta) {
        StackPane recuadro = new StackPane();
        recuadro.getStyleClass().add("foto");
        recuadro.setPrefSize(tamano, tamano);
        recuadro.setMaxSize(tamano, tamano);
        ponerFoto(recuadro, ruta);
        return recuadro;
    }

    /** Cambia la imagen que muestra un recuadro creado con {@link #foto}. */
    public static void ponerFoto(StackPane recuadro, String ruta) {
        double tamano = recuadro.getPrefWidth();
        if (ruta != null && !ruta.isBlank() && new File(ruta).isFile()) {
            ImageView imagen = new ImageView(new Image(new File(ruta).toURI().toString(), tamano, tamano, true, true));
            recuadro.getChildren().setAll(imagen);
        } else {
            recuadro.getChildren().setAll(new Label("Foto"));
        }
    }

    /** Ejecuta una acción y, si falla, muestra el motivo en un mensaje. */
    public static void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException e) {
            mostrarError(mensajeDe(e));
        }
    }

    public static void mostrarError(String mensaje) {
        mostrar(Alert.AlertType.ERROR, "No se pudo completar la acción", mensaje);
    }

    public static void mostrarAviso(String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, "Listo", mensaje);
    }

    private static void mostrar(Alert.AlertType tipo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle("VeterItson");
        alerta.setHeaderText(encabezado);
        alerta.showAndWait();
    }

    private static HostServices servicios;

    /** Lo llama App al arrancar para poder abrir páginas en el navegador. */
    static void iniciarNavegadorWeb(HostServices serviciosApp) {
        servicios = serviciosApp;
    }

    /** Abre una página en el navegador predeterminado. */
    public static void abrirEnNavegador(String url) {
        if (servicios == null) {
            throw new IllegalStateException("No se pudo abrir el navegador. Abre manualmente:\n" + url);
        }
        servicios.showDocument(url);
    }

    private static final NumberFormat FORMATO_DINERO = NumberFormat.getCurrencyInstance(Locale.of("es", "MX"));

    /** 350.0 → "$350.00 MXN". */
    public static String dinero(double monto) {
        return FORMATO_DINERO.format(monto) + " MXN";
    }

    /** Convierte una excepción en un mensaje entendible para el usuario. */
    static String mensajeDe(Throwable error) {
        // Las validaciones de los BO y de la pasarela de pago ya traen un mensaje claro
        if (error instanceof IllegalArgumentException || error instanceof IllegalStateException) {
            return error.getMessage();
        }
        Throwable causa = error;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }
        String detalle = causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
        if (detalle.contains("Duplicate entry")) {
            return "Ya existe un registro con esos datos.\n\n" + detalle;
        }
        return "Ocurrió un error con la base de datos.\n\n" + detalle;
    }
}

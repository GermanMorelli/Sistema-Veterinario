package com.mycompany.veteritson.pantallas;

import java.util.function.Supplier;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;

/**
 * Cambia la pantalla que se muestra en el centro de la ventana.
 */
public final class Navegador {

    private static BorderPane ventana;

    private Navegador() {
    }

    /** Guarda la ventana principal donde se mostrarán las pantallas. */
    static void iniciar(BorderPane ventanaPrincipal) {
        ventana = ventanaPrincipal;
    }

    /**
     * Crea y muestra una pantalla. Si al crearla falla la consulta a la base
     * de datos, se avisa al usuario y se queda la pantalla actual.
     */
    public static void ir(Supplier<? extends Node> pantalla) {
        Componentes.ejecutar(() -> {
            ScrollPane desplazable = new ScrollPane(pantalla.get());
            desplazable.setFitToWidth(true);
            desplazable.setFitToHeight(true);
            ventana.setCenter(desplazable);
        });
    }

    /** Regresa a la pantalla de inicio. */
    public static void irAInicio() {
        ir(PantallaInicio::new);
    }
}

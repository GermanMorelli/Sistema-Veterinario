package com.mycompany.veteritson.pantallas;

import com.mycompany.veteritson.negocio.FabricaNegocio;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Punto de entrada: se conecta a la base de datos, crea la ventana con el
 * menú lateral y abre la pantalla de inicio.
 */
public class App extends Application {

    @Override
    public void start(Stage escenario) {
        try {
            FabricaNegocio.iniciar();
        } catch (RuntimeException e) {
            Componentes.mostrarError("No se pudo conectar a la base de datos.\n"
                    + "Revisa que MySQL esté encendido, que exista la base 'veteritson' "
                    + "(BD/veteritson.sql) y los datos de dao/src/main/resources/db.properties.\n\n"
                    + Componentes.mensajeDe(e));
            Platform.exit();
            return;
        }

        Componentes.iniciarNavegadorWeb(getHostServices());

        BorderPane ventana = new BorderPane();
        ventana.setLeft(new MenuLateral());

        Navegador.iniciar(ventana);
        Navegador.irAInicio();

        Scene escena = new Scene(ventana, 1000, 650);
        escena.getStylesheets().add(App.class.getResource("estilos.css").toExternalForm());

        escenario.setTitle("VeterItson");
        escenario.setScene(escena);
        escenario.show();
    }

    @Override
    public void stop() {
        FabricaNegocio.cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

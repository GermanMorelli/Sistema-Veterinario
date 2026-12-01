package com.mycompany.veteritson.pantallas;

import com.mycompany.veteritson.negocio.FabricaNegocio;
import com.mycompany.veteritson.negocio.IPagoBO;
import dto.CobroDTO;
import java.util.function.Supplier;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Cobro con Stripe Checkout (modo prueba): abre la página de pago en el navegador
 * y espera, consultando a Stripe cada 3 segundos, a que el pago se complete.
 * Solo si el cliente paga se ejecuta el registro (cita o vacuna); si no paga, no se registra nada.
 */
public final class DialogoPago {

    private DialogoPago() {
    }

    /**
     * Cobra y, si el cliente paga, registra.
     *
     * @param cobro     cobro ya abierto en Stripe (IPagoBO.iniciarCobro…)
     * @param registrar guarda la cita o vacuna; solo se llama cuando Stripe confirma el pago
     * @return lo registrado, o null si no se pagó o no se pudo registrar
     */
    public static <T> T cobrar(CobroDTO cobro, Supplier<T> registrar) {
        IPagoBO pagos = FabricaNegocio.pagos();

        Stage ventana = new Stage();
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setTitle("Confirmar pago");

        Label estado = new Label("¿Confirmar pago?");
        ProgressIndicator progreso = new ProgressIndicator();
        progreso.setPrefSize(24, 24);
        progreso.setVisible(false);
        boolean[] pagado = {false};

        // Consulta a Stripe en segundo plano para no congelar la ventana
        ScheduledService<Boolean> consulta = new ScheduledService<>() {
            @Override
            protected Task<Boolean> createTask() {
                return new Task<>() {
                    @Override
                    protected Boolean call() {
                        return pagos.consultarPagado(cobro);
                    }
                };
            }
        };
        consulta.setDelay(Duration.seconds(3));
        consulta.setPeriod(Duration.seconds(3));
        consulta.setOnSucceeded(evento -> {
            estado.setText("Esperando el pago…");
            if (Boolean.TRUE.equals(consulta.getValue())) {
                consulta.cancel();
                pagado[0] = true;
                ventana.close();
            }
        });
        consulta.setOnFailed(evento -> estado.setText("Esperando el pago…"));
        ventana.setOnHidden(evento -> consulta.cancel());

        // Al confirmar se abre la página de pago y se empieza a esperar el pago
        Button confirmar = Componentes.botonPrincipal("Confirmar pago", () -> { });
        boolean[] confirmado = {false};
        confirmar.setOnAction(evento -> {
            Componentes.ejecutar(() -> Componentes.abrirEnNavegador(cobro.getUrl()));
            if (!confirmado[0]) {
                confirmado[0] = true;
                estado.setText("Esperando el pago…");
                progreso.setVisible(true);
                consulta.start();
            }
        });

        VBox contenido = new VBox(12,
                Componentes.texto(cobro.getDescripcion(), "subtitulo"),
                Componentes.texto(Componentes.dinero(cobro.getMonto()), "total"),
                new HBox(10, progreso, estado),
                Componentes.botones(Componentes.botonSecundario("Cancelar", ventana::close), confirmar));
        contenido.setPadding(new Insets(20));
        contenido.getStyleClass().add("tarjeta");

        Scene escena = new Scene(contenido, 420, 220);
        escena.getStylesheets().add(App.class.getResource("estilos.css").toExternalForm());
        ventana.setScene(escena);

        ventana.showAndWait();

        // Si se cerró sin pago, se cierra la sesión de Stripe para que ya no se pueda pagar
        if (!pagado[0]) {
            try {
                pagado[0] = pagos.cancelarCobro(cobro);
            } catch (RuntimeException e) {
                Componentes.mostrarError("No se pudo cancelar el pago.\n\n" + Componentes.mensajeDe(e));
                return null;
            }
        }
        if (!pagado[0]) {
            Componentes.mostrarAviso("Pago cancelado.");
            return null;
        }
        try {
            return registrar.get();
        } catch (RuntimeException e) {
            Componentes.mostrarError(Componentes.mensajeDe(e));
            return null;
        }
    }
}

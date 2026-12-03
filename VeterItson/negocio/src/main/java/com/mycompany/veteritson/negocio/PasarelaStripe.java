package com.mycompany.veteritson.negocio;

import com.stripe.StripeClient;
import com.stripe.exception.AuthenticationException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.Executors;

/**
 * Cobra con Stripe Checkout en MODO PRUEBA.
 *
 * La clave secreta de prueba (sk_test_...) se toma de:
 * 1. La variable de entorno STRIPE_CLAVE_SECRETA, o
 * 2. El archivo %USERPROFILE%\.veteritson\stripe.properties (stripe.claveSecreta=sk_test_...), o
 * 3. El archivo stripe.properties incluido en el proyecto (negocio/src/main/resources).
 * Las claves reales (sk_live_) se rechazan.
 *
 * Al terminar de pagar, Stripe redirige a una pequeña página local
 * (http://localhost:puerto/pago/exito) que le dice al usuario que regrese a la app.
 */
public class PasarelaStripe implements IPasarelaPago {

    public static final Path ARCHIVO_CONFIGURACION =
            Path.of(System.getProperty("user.home"), ".veteritson", "stripe.properties");

    private StripeClient cliente;
    private HttpServer servidorRetorno;

    @Override
    public SesionPago crearSesion(String descripcion, long centavos, String moneda, String referencia) {
        SessionCreateParams parametros = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(urlRetorno() + "/pago/exito")
                .setCancelUrl(urlRetorno() + "/pago/cancelado")
                .setClientReferenceId(referencia)
                .putMetadata("referencia", referencia)
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency(moneda)
                                .setUnitAmount(centavos)
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName(descripcion)
                                        .build())
                                .build())
                        .build())
                .build();
        try {
            Session sesion = cliente().v1().checkout().sessions().create(parametros);
            return new SesionPago(sesion.getId(), sesion.getUrl());
        } catch (StripeException e) {
            throw errorDeStripe(e);
        }
    }

    @Override
    public boolean estaPagada(String idSesion) {
        try {
            Session sesion = cliente().v1().checkout().sessions().retrieve(idSesion);
            return "paid".equals(sesion.getPaymentStatus());
        } catch (StripeException e) {
            throw errorDeStripe(e);
        }
    }

    @Override
    public void expirar(String idSesion) {
        try {
            cliente().v1().checkout().sessions().expire(idSesion);
        } catch (StripeException e) {
            throw errorDeStripe(e);
        }
    }

    @Override
    public void reembolsar(String idSesion) {
        try {
            Session sesion = cliente().v1().checkout().sessions().retrieve(idSesion);
            cliente().v1().refunds().create(RefundCreateParams.builder()
                    .setPaymentIntent(sesion.getPaymentIntent())
                    .build());
        } catch (StripeException e) {
            throw errorDeStripe(e);
        }
    }

    @Override
    public synchronized void cerrar() {
        if (servidorRetorno != null) {
            servidorRetorno.stop(0);
            servidorRetorno = null;
        }
    }

    private synchronized StripeClient cliente() {
        if (cliente == null) {
            cliente = new StripeClient(leerClave());
        }
        return cliente;
    }

    private static String leerClave() {
        String clave = System.getenv("STRIPE_CLAVE_SECRETA");
        if ((clave == null || clave.isBlank()) && Files.isRegularFile(ARCHIVO_CONFIGURACION)) {
            Properties archivo = new Properties();
            try (InputStream entrada = Files.newInputStream(ARCHIVO_CONFIGURACION)) {
                archivo.load(entrada);
            } catch (IOException e) {
                throw new UncheckedIOException("No se pudo leer " + ARCHIVO_CONFIGURACION, e);
            }
            clave = archivo.getProperty("stripe.claveSecreta");
        }
        if (clave == null || clave.isBlank()) {
            try (InputStream entrada = PasarelaStripe.class.getResourceAsStream("/stripe.properties")) {
                if (entrada != null) {
                    Properties archivo = new Properties();
                    archivo.load(entrada);
                    clave = archivo.getProperty("stripe.claveSecreta");
                }
            } catch (IOException e) {
                throw new UncheckedIOException("No se pudo leer stripe.properties del proyecto", e);
            }
        }
        clave = clave == null ? "" : clave.trim();
        if (clave.isEmpty()) {
            throw new IllegalStateException("Falta la clave secreta de prueba de Stripe.\n"
                    + "Pégala en " + ARCHIVO_CONFIGURACION + " (stripe.claveSecreta=sk_test_...) "
                    + "o en la variable de entorno STRIPE_CLAVE_SECRETA.\n"
                    + "La encuentras en dashboard.stripe.com → Developers → API keys (modo prueba).");
        }
        if (!clave.startsWith("sk_test_") && !clave.startsWith("rk_test_")) {
            throw new IllegalStateException("Solo se permiten claves de PRUEBA de Stripe (sk_test_...). "
                    + "Revisa " + ARCHIVO_CONFIGURACION + ".");
        }
        return clave;
    }

    private static IllegalStateException errorDeStripe(StripeException e) {
        if (e instanceof AuthenticationException) {
            return new IllegalStateException("Stripe rechazó la clave secreta. Revisa que sea la clave de prueba "
                    + "correcta en " + ARCHIVO_CONFIGURACION + ".", e);
        }
        return new IllegalStateException("Error al comunicarse con Stripe: " + e.getMessage(), e);
    }

    /** Levanta (una sola vez) el servidor local al que Stripe regresa después de pagar. */
    private synchronized String urlRetorno() {
        if (servidorRetorno == null) {
            try {
                servidorRetorno = HttpServer.create(
                        new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            } catch (IOException e) {
                throw new UncheckedIOException("No se pudo iniciar la página local de retorno del pago", e);
            }
            servidorRetorno.createContext("/pago/exito", intercambio -> responder(intercambio,
                    "¡Pago recibido!", "Ya puedes regresar a VeterItson; el pago se registrará en unos segundos."));
            servidorRetorno.createContext("/pago/cancelado", intercambio -> responder(intercambio,
                    "Pago cancelado", "No se hizo ningún cargo. Puedes intentarlo de nuevo desde VeterItson."));
            servidorRetorno.setExecutor(Executors.newSingleThreadExecutor(tarea -> {
                Thread hilo = new Thread(tarea, "retorno-stripe");
                hilo.setDaemon(true);
                return hilo;
            }));
            servidorRetorno.start();
        }
        return "http://localhost:" + servidorRetorno.getAddress().getPort();
    }

    private static void responder(HttpExchange intercambio, String titulo, String mensaje) throws IOException {
        String html = "<!doctype html><html lang='es'><head><meta charset='utf-8'><title>VeterItson</title></head>"
                + "<body style='font-family:Segoe UI,sans-serif;background:#d9d9d9;display:flex;"
                + "justify-content:center;align-items:center;height:100vh;margin:0'>"
                + "<div style='background:white;padding:32px 40px;border-radius:12px;text-align:center'>"
                + "<h1 style='color:#6750a4'>" + titulo + "</h1><p>" + mensaje + "</p></div></body></html>";
        byte[] cuerpo = html.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        intercambio.sendResponseHeaders(200, cuerpo.length);
        try (OutputStream salida = intercambio.getResponseBody()) {
            salida.write(cuerpo);
        }
    }
}

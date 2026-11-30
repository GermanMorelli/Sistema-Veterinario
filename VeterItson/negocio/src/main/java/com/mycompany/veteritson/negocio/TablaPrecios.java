package com.mycompany.veteritson.negocio;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Properties;

/**
 * Precios de las citas, tomados de negocio/src/main/resources/precios.properties.
 * (El precio de cada vacuna está en el catálogo del almacén.)
 * Las claves se escriben sin acentos y con guion bajo: "Chequeo general" → cita.chequeo_general.
 */
public class TablaPrecios {

    private final Properties precios = new Properties();

    public TablaPrecios() {
        try (InputStream entrada = TablaPrecios.class.getResourceAsStream("/precios.properties")) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró precios.properties");
            }
            precios.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer precios.properties", e);
        }
    }

    /** Precio de una cita según su motivo; si el motivo no tiene precio propio se usa cita.otro. */
    public double precioCita(String motivo) {
        return precio("cita." + clave(motivo), "cita.otro");
    }

    private double precio(String clave, String claveGeneral) {
        String valor = precios.getProperty(clave, precios.getProperty(claveGeneral));
        if (valor == null) {
            throw new IllegalStateException("Falta el precio '" + claveGeneral + "' en precios.properties");
        }
        return Double.parseDouble(valor.trim());
    }

    /** "Baño" → "bano", "Chequeo general" → "chequeo_general". */
    static String clave(String texto) {
        String sinAcentos = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
    }
}

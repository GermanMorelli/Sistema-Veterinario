package com.mycompany.veteritson.pantallas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Valores fijos de la clínica que se usan en las pantallas.
 * Los días y estados coinciden con los ENUM de la base de datos.
 */
public final class Catalogos {

    private Catalogos() {
    }

    /** Días de atención, en el mismo formato que la base de datos. */
    public static final List<String> DIAS = List.of("Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado");

    /** Horario de citas: de 10:00 a 18:00, cada hora. */
    public static final List<LocalTime> HORAS = List.of(
            LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0), LocalTime.of(13, 0),
            LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0),
            LocalTime.of(18, 0));

    public static final List<String> MOTIVOS = List.of("Baño", "Chequeo general", "Estetica", "Vacunas");

    public static final List<String> SEXOS = List.of("Macho", "Hembra");

    /** Estados al aplicar una vacuna (las dos requieren pago; "Pendiente" = dosis programada). */
    public static final List<String> ESTADOS_VACUNA = List.of("Aplicada", "Pendiente");

    /** Una cita pagada se agenda directamente como confirmada. */
    public static final String CITA_CONFIRMADA = "Confirmada";

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);

    /** Nombre del día ("Lunes", "Miercoles"...) tal como se guarda en la base de datos. */
    public static String dia(LocalDate fecha) {
        DayOfWeek dia = fecha.getDayOfWeek();
        return switch (dia) {
            case MONDAY -> "Lunes";
            case TUESDAY -> "Martes";
            case WEDNESDAY -> "Miercoles";
            case THURSDAY -> "Jueves";
            case FRIDAY -> "Viernes";
            case SATURDAY -> "Sabado";
            case SUNDAY -> "Domingo";
        };
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    public static String hora(LocalTime hora) {
        return hora == null ? "" : FORMATO_HORA.format(hora);
    }
}

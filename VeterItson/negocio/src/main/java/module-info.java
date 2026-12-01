/** Módulo de reglas y operaciones del sistema. */
module veteritson.negocio {
    // La presentación solo ve DTOs; las entidades son un detalle interno de negocio y persistencia
    requires transitive veteritson.dto;
    requires veteritson.entidades;
    requires veteritson.dao;
    // Pasarela de pago Stripe y página local de retorno después de pagar
    requires com.stripe;
    requires jdk.httpserver;

    exports com.mycompany.veteritson.negocio;
}

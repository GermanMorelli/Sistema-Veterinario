/** Módulo de reglas y operaciones del sistema. */
module veteritson.negocio {
    // La presentación solo ve DTOs; las entidades son un detalle interno de negocio y persistencia
    requires transitive veteritson.dto;
    requires veteritson.entidades;
    requires veteritson.dao;

    exports com.mycompany.veteritson.negocio;
}

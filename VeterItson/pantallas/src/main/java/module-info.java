module veteritson.pantallas {
    requires javafx.controls;
    // Solo negocio (interfaces I…BO) y DTOs: la presentación no conoce las entidades
    requires veteritson.negocio;
    requires veteritson.dto;

    exports com.mycompany.veteritson.pantallas;
}

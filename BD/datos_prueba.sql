-- -----------------------------------------------------------------------------
-- Datos de prueba para VeterItson.
-- Ejecutar DESPUES de veteritson.sql (sobre la base recien creada).
-- Las citas usan fechas relativas a hoy para que aparezcan en la agenda.
-- -----------------------------------------------------------------------------
USE veteritson;

INSERT INTO veterinario (idVeterinario, nombre, telefono, correo, cedula) VALUES
    (1, 'Dra. Ana Garcia',   '6441234567', 'ana.garcia@veteritson.mx',   'CED-100234'),
    (2, 'Dr. Carlos Ruiz',   '6442345678', 'carlos.ruiz@veteritson.mx',  'CED-100567'),
    (3, 'Dra. Sofia Medina', '6443456789', 'sofia.medina@veteritson.mx', 'CED-100890');

INSERT INTO veterinario_dias_disponibles (idVeterinario, dia) VALUES
    (1, 'Lunes'), (1, 'Martes'), (1, 'Miercoles'),
    (2, 'Jueves'), (2, 'Viernes'), (2, 'Sabado'),
    (3, 'Lunes'), (3, 'Miercoles'), (3, 'Viernes');

INSERT INTO cliente (idCliente, nombre, telefono, correo) VALUES
    (1, 'Mario Gomez',    '6441112233', 'mario.gomez@gmail.com'),
    (2, 'Karla Gonzalez', '6442223344', 'karla.gonzalez@gmail.com'),
    (3, 'Luis Perez',     '6443334455', 'luis.perez@hotmail.com');

INSERT INTO mascota (idMascota, nombre, especie, raza, sexo, peso, imagen, idCliente) VALUES
    (1, 'Julian',      'Cuy',   'Cuy peruano', 'Macho',  0.70, NULL, 1),
    (2, 'Luna',        'Perro', 'Chihuahua',   'Hembra', 2.50, NULL, 2),
    (3, 'Tutancamon',  'Perro', 'Pug',         'Macho',  8.00, NULL, 3);

INSERT INTO cartilla (idCartilla, fechaCreacion, idMascota) VALUES
    (1, CURDATE() - INTERVAL 90 DAY, 1),
    (2, CURDATE() - INTERVAL 60 DAY, 2),
    (3, CURDATE() - INTERVAL 30 DAY, 3);

-- Catalogo del almacen
INSERT INTO vacuna (idVacuna, nombreComercial, fabricante, registroSanitario, presentacion, existencias, precio) VALUES
    (1, 'Nobivac Rabies',       'MSD Salud Animal', 'Q-0273-118', 'Frasco 1 dosis (1 ml)',      25, 450.00),
    (2, 'Vanguard Plus 5',      'Zoetis',           'Q-0042-205', 'Frasco 1 dosis (1 ml)',      18, 520.00),
    (3, 'Drontal Plus',         'Elanco',           'Q-1103-087', 'Caja con 2 tabletas',        30, 280.00),
    (4, 'Nobivac Puppy DP',     'MSD Salud Animal', 'Q-0273-131', 'Frasco 1 dosis (1 ml)',       0, 480.00);

-- Vacunas aplicadas (renglones de la cartilla)
INSERT INTO aplicacion (fechaAplicacion, lote, estado, idCartilla, idVacuna) VALUES
    (CURDATE() - INTERVAL 45 DAY, 'L-23456', 'Aplicada',  1, 3),
    (CURDATE() - INTERVAL 20 DAY, 'L-12556', 'Aplicada',  2, 1),
    (CURDATE() + INTERVAL 7 DAY,  'L-45687', 'Pendiente', 3, 2);

INSERT INTO cita (fecha, hora, motivo, estado, idVeterinario, idCliente, idMascota) VALUES
    (CURDATE(),                   '10:00:00', 'Chequeo general', 'Confirmada', 1, 1, 1),
    (CURDATE() + INTERVAL 1 DAY,  '12:00:00', 'Vacunas',         'Confirmada', 3, 2, 2),
    (CURDATE() + INTERVAL 2 DAY,  '16:00:00', 'Baño',            'Confirmada', 2, 3, 3);

-- Pagos recibidos: todo lo agendado ya esta pagado (citas: precios.properties; vacunas: precio del catalogo).
-- Las referencias de Stripe son ficticias (datos de ejemplo).
INSERT INTO pago (concepto, idCita, idAplicacion, descripcion, monto, estado, stripeSesionId, fechaPago) VALUES
    ('Cita',   1, NULL, 'Cita Chequeo general - Julian',  350.00, 'Pagado', 'cs_test_ejemplo_1', NOW() - INTERVAL 2 DAY),
    ('Cita',   2, NULL, 'Cita Vacunas - Luna',            400.00, 'Pagado', 'cs_test_ejemplo_2', NOW() - INTERVAL 1 DAY),
    ('Cita',   3, NULL, 'Cita Baño - Tutancamon',         250.00, 'Pagado', 'cs_test_ejemplo_3', NOW() - INTERVAL 1 DAY),
    ('Vacuna', NULL, 1, 'Vacuna Drontal Plus - Julian',   280.00, 'Pagado', 'cs_test_ejemplo_4', NOW() - INTERVAL 45 DAY),
    ('Vacuna', NULL, 2, 'Vacuna Nobivac Rabies - Luna',   450.00, 'Pagado', 'cs_test_ejemplo_5', NOW() - INTERVAL 20 DAY),
    ('Vacuna', NULL, 3, 'Vacuna Vanguard Plus 5 - Tutancamon', 520.00, 'Pagado', 'cs_test_ejemplo_6', NOW() - INTERVAL 1 DAY);

USE modulo6;

-- =========================
-- USUARIOS
-- =========================
INSERT INTO usuario (nombre, email, password)
VALUES ('Juan Perez', 'juan.perez@email.com', 'password123'),
       ('Maria Lopez', 'maria.lopez@email.com', 'password123'),
       ('Carlos Hernandez', 'carlos.hernandez@email.com', 'password123'),
       ('Ana Garcia', 'ana.garcia@email.com', 'password123'),
       ('Luis Martinez', 'luis.martinez@email.com', 'password123'),
       ('Sofia Ramirez', 'sofia.ramirez@email.com', 'password123'),
       ('Pedro Sanchez', 'pedro.sanchez@email.com', 'password123'),
       ('Laura Torres', 'laura.torres@email.com', 'password123'),
       ('vendedor', 'vendedor@email.com', 'password123'),
       ('comprador', 'comprador@email.com', 'password123');

-- =========================
-- USUARIO_ROL
-- =========================
INSERT INTO usuario_rol (id_usuario, id_rol)
VALUES (1, 2), -- Juan vendedor
       (2, 1), -- Maria comprador
       (3, 2), -- Carlos vendedor
       (4, 1), -- Ana comprador
       (5, 2), -- Luis vendedor
       (6, 1), -- Sofia comprador
       (7, 1), -- Pedro comprador
       (8, 2), -- Laura vendedor

-- Users with both roles
       (2, 2),
       (5, 1),

-- Nuevos usuarios asignados con rol correspondiente
       (9, 2), -- vendedor (rol vendedor)
       (10, 1); -- comprador (rol comprador)

-- =========================
-- PROPIEDADES
-- =========================
INSERT INTO propiedad
    (tipo, titulo, descripcion, precio, ubicacion, id_usuario)
VALUES ('casa',
        'Casa moderna de dos pisos',
        'Casa con jardín y cochera para dos autos.',
        2500000.00,
        'Guadalajara, Jalisco',
        1),
       ('departamento',
        'Departamento céntrico',
        'Departamento cerca de universidades y centros comerciales.',
        1650000.00,
        'Monterrey, Nuevo León',
        3),
       ('terreno',
        'Terreno residencial',
        'Terreno listo para construir.',
        980000.00,
        'Querétaro, Querétaro',
        5),
       ('oficina',
        'Oficina corporativa',
        'Oficina equipada en edificio ejecutivo.',
        4200000.00,
        'Ciudad de México',
        8),
       ('local',
        'Local comercial',
        'Excelente ubicación para restaurante.',
        3100000.00,
        'León, Guanajuato',
        1),
       ('quinta',
        'Quinta campestre',
        'Ideal para descanso de fin de semana.',
        5600000.00,
        'Valle de Bravo, Estado de México',
        3),
       ('casa',
        'Casa familiar',
        'Casa de un nivel con patio amplio.',
        1850000.00,
        'Puebla, Puebla',
        5);

-- =========================
-- DETALLE CASA
-- (Solo para propiedades tipo casa)
-- =========================
INSERT INTO propiedad_detalle
    (id_propiedad, habitaciones, banos, area, construidos)
VALUES (1, 4, 3, 320, 250),
       (7, 3, 2, 240, 180);

-- =========================
-- TRANSACCIONES
-- =========================
INSERT INTO transaccion
    (id_propiedad, id_comprador, id_vendedor, precio_final)
VALUES (1, 2, 1, 2450000.00),
       (2, 4, 3, 1600000.00),
       (3, 6, 5, 950000.00),
       (4, 7, 8, 4150000.00);

-- =========================
-- BUSQUEDAS
-- =========================
INSERT INTO busqueda
    (id_usuario, tipo_propiedad, precio_min, precio_max, ubicacion)
VALUES (2, 'casa', 1500000.00, 3000000.00, 'Guadalajara'),
       (4, 'departamento', 1000000.00, 2000000.00, 'Monterrey'),
       (6, 'terreno', 500000.00, 1200000.00, 'Querétaro'),
       (7, 'oficina', 3000000.00, 5000000.00, 'Ciudad de México'),
       (2, 'quinta', 4000000.00, 7000000.00, 'Valle de Bravo'),
       (5, NULL, 1000000.00, 6000000.00, 'León');
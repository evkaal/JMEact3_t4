-- Datos semilla para probar el CRUD nada mas arrancar.
-- INSERT IGNORE + id fijo: se puede ejecutar en cada arranque sin duplicar.
INSERT IGNORE INTO categorias (id, nombre) VALUES
(1, 'Electronica'),
(2, 'Hogar'),
(3, 'Deportes');

INSERT IGNORE INTO productos (id, nombre, precio, categoria_id) VALUES
(1, 'Laptop HP 15', 12999.00, 1),
(2, 'Television Samsung 55"', 8999.00, 1),
(3, 'Silla de escritorio', 1499.00, 2),
(4, 'Balon de futbol', 349.00, 3);

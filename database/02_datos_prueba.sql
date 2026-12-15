-- =====================================================================
-- Datos iniciales de prueba (uno por cada rol). Contraseñas de DEMOSTRACIÓN:
--   admin@modoguardian.cl      / Admin2026!    (ADMIN)
--   supervisor@modoguardian.cl / Super2026!    (SUPERVISOR)
--   operador@modoguardian.cl   / Opera2026!    (OPERADOR)
--   cliente@modoguardian.cl    / Cliente2026!  (CLIENTE)
-- Hashes BCrypt (costo 10). Cambiarlas antes de cualquier uso real.
-- =====================================================================
USE modoguardian_usuarios;
INSERT IGNORE INTO usuarios (nombre, email, password_hash, telefono, rol, activo, fecha_creacion, fecha_actualizacion) VALUES
('Administrador',      'admin@modoguardian.cl',      '$2a$10$WL.laE7KQJy8lxNKH4DvVu2cSO/Om9a0F6XWvuqWNJu6ZhizpSuuO', '+56911111111', 'ADMIN',      1, NOW(6), NOW(6)),
('Sofía Supervisora',  'supervisor@modoguardian.cl', '$2a$10$wh7oJVHFbbO6/Q487rj/fedc1aLvKjRndjOAmasPt9tCE0hUj5C6C', '+56922222222', 'SUPERVISOR', 1, NOW(6), NOW(6)),
('Óscar Operador',     'operador@modoguardian.cl',   '$2a$10$Ap/HHrHqFe953fEkV5mopel1/4daz3h.HOvWeCOhQJMSPsqhI00Gu', '+56933333333', 'OPERADOR',   1, NOW(6), NOW(6)),
('Carla Cliente',      'cliente@modoguardian.cl',    '$2a$10$8/yKYKQ0Jg6c5eZiy6KDduOzM8Sn.DqiOTKL5txvW/EhLWO2beRJW', '+56944444444', 'CLIENTE',    1, NOW(6), NOW(6));

USE modoguardian_operaciones;
INSERT IGNORE INTO clientes (id, nombre, rut, email, telefono, direccion, fecha_creacion, fecha_actualizacion) VALUES
(1, 'Carla Cliente',        '15678234-3', 'cliente@modoguardian.cl', '+56944444444', 'Av. Providencia 1234, Providencia', NOW(6), NOW(6)),
(2, 'Ferretería Los Andes', '76543210-3', 'contacto@losandes.cl',    '+56225551234', 'San Diego 850, Santiago',          NOW(6), NOW(6)),
(3, 'Minimarket El Sol',    '77123456-9', 'ventas@elsol.cl',         NULL,           'Gran Avenida 5600, San Miguel',     NOW(6), NOW(6));

INSERT IGNORE INTO pedidos (id, cliente_id, descripcion, monto, estado, creado_por, fecha_creacion, fecha_actualizacion) VALUES
(1, 1, 'Notebook 14" + mouse inalámbrico', 459990.00, 'PENDIENTE', 'supervisor@modoguardian.cl', NOW(6), NOW(6)),
(2, 2, '20 sacos de cemento',              119800.00, 'EN_RUTA',   'supervisor@modoguardian.cl', NOW(6), NOW(6)),
(3, 3, 'Caja de bebidas surtidas',          45500.00, 'PENDIENTE', 'admin@modoguardian.cl',      NOW(6), NOW(6));

-- Usuario de aplicación con permisos solo sobre las dos bases del proyecto.
-- Ejecutar como root DESPUÉS de 01_schema.sql. Cambia la contraseña si lo deseas
-- (y usa la misma en la variable de entorno DB_PASSWORD de los microservicios).
CREATE USER IF NOT EXISTS 'modoguardian'@'%' IDENTIFIED BY 'mg_local_2026';
GRANT ALL PRIVILEGES ON modoguardian_usuarios.* TO 'modoguardian'@'%';
GRANT ALL PRIVILEGES ON modoguardian_operaciones.* TO 'modoguardian'@'%';
FLUSH PRIVILEGES;

-- init.sql
-- Este script se ejecuta automáticamente la primera vez que el contenedor de PostgreSQL arranca.

-- Crea las bases de datos para cada microservicio
CREATE DATABASE clientes_db;
CREATE DATABASE solicitudes_db;
CREATE DATABASE traslados_db;

-- Opcional: Puedes crear usuarios específicos para cada base de datos si quieres más seguridad,
-- pero por ahora, usaremos el usuario 'postgres' para todas.

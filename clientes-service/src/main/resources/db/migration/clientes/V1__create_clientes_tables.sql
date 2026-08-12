DROP TABLE IF EXISTS CONTENEDORES CASCADE;
DROP TABLE IF EXISTS CLIENTES CASCADE;
DROP TABLE IF EXISTS ESTADOS_CONTENEDORES CASCADE;

-- 1. ESTADOS (Para contenedores)
CREATE TABLE ESTADOS_CONTENEDORES (
                         ID_ESTADO_CONTENEDOR BIGSERIAL PRIMARY KEY,
                         NOMBRE VARCHAR(255) NOT NULL,
                         DESCRIPCION VARCHAR(255) NOT NULL
);

-- 2. CLIENTES
CREATE TABLE CLIENTES (
                          ID_CLIENTE BIGSERIAL PRIMARY KEY,
                          APELLIDO VARCHAR(255) NOT NULL,
                          NOMBRE VARCHAR(255) NOT NULL,
                          TELEFONO VARCHAR(255) NOT NULL,
                          EMAIL VARCHAR(255) NOT NULL UNIQUE -- Asumo que el email debe ser único
);

-- 3. CONTENEDORES
CREATE TABLE CONTENEDORES (
                              ID_CONTENEDOR BIGSERIAL PRIMARY KEY,
                              PESO_KG DOUBLE PRECISION NOT NULL,
                              VOLUMEN_M3 DOUBLE PRECISION NOT NULL,
                              ID_CLIENTE BIGINT NOT NULL, -- FK a CLIENTES
                              ID_ESTADO_CONTENEDOR BIGINT, --FK a ESTADOS

                              CONSTRAINT FK_CONTENEDORES_CLIENTE
                                  FOREIGN KEY (ID_CLIENTE)
                                      REFERENCES CLIENTES(ID_CLIENTE),

                              CONSTRAINT FK_CONTENEDORES_ESTADO
                                  FOREIGN KEY (ID_ESTADO_CONTENEDOR)
                                      REFERENCES ESTADOS_CONTENEDORES(ID_ESTADO_CONTENEDOR)
);

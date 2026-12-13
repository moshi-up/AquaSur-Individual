CREATE DATABASE IF NOT EXISTS aquasur
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE aquasur;

CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(10) PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(254) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS orden (
    codigo VARCHAR(40) PRIMARY KEY,
    rut_cliente VARCHAR(10) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    tipo_servicio ENUM('POR_PESO', 'EN_SECO') NOT NULL,
    modalidad ENUM('NORMAL', 'EXPRES') NOT NULL,
    estado ENUM('PENDIENTE', 'ENTREGADA') NOT NULL DEFAULT 'PENDIENTE',
    peso_kg DECIMAL(12, 3),
    categoria ENUM('CAMISA', 'PANTALON', 'CHAQUETA', 'ABRIGO'),
    cantidad INT,

    CONSTRAINT fk_orden_cliente
        FOREIGN KEY (rut_cliente) REFERENCES cliente (rut)
        ON DELETE RESTRICT ON UPDATE RESTRICT,

    CONSTRAINT chk_orden_datos_servicio CHECK (
        (tipo_servicio = 'POR_PESO'
            AND peso_kg IS NOT NULL AND peso_kg >= 1
            AND categoria IS NULL AND cantidad IS NULL)
        OR
        (tipo_servicio = 'EN_SECO'
            AND peso_kg IS NULL AND categoria IS NOT NULL
            AND cantidad IS NOT NULL AND cantidad > 0)
    )
) ENGINE = InnoDB;
CREATE TABLE proveedor (
    rut VARCHAR2(10) PRIMARY KEY,
    nombre VARCHAR2(100) NOT NULL,
    telefono VARCHAR2(9) NOT NULL,

    CONSTRAINT chk_proveedor_nombre
        CHECK (LENGTH(TRIM(nombre)) >= 3),

    CONSTRAINT chk_proveedor_telefono
        CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))
);


CREATE TABLE prenda (
    codigo VARCHAR2(7) PRIMARY KEY,
    nombre VARCHAR2(100) NOT NULL,
    precio_base NUMBER(10, 2) NOT NULL,
    estado VARCHAR2(20) DEFAULT 'Ingresada' NOT NULL,
    tipo VARCHAR2(8) NOT NULL,
    proveedor_rut VARCHAR2(10) NOT NULL,

    CONSTRAINT chk_prenda_codigo
        CHECK (REGEXP_LIKE(codigo, '^[A-Z]{3}-[0-9]{3}$')),

    CONSTRAINT chk_prenda_precio
        CHECK (
            precio_base > 0
            AND precio_base <= 180000
            AND precio_base = TRUNC(precio_base)
        ),

    CONSTRAINT chk_prenda_estado
        CHECK (
            estado IN (
                'Ingresada',
                'En exhibición',
                'Reservada',
                'Vendida'
            )
        ),

    CONSTRAINT chk_prenda_tipo
        CHECK (tipo IN ('SUPERIOR', 'INFERIOR')),

    CONSTRAINT fk_prenda_proveedor
        FOREIGN KEY (proveedor_rut)
        REFERENCES proveedor(rut)
);


CREATE TABLE prenda_superior (
    codigo VARCHAR2(7) PRIMARY KEY,
    talla VARCHAR2(2) NOT NULL,
    manga VARCHAR2(12) NOT NULL,

    CONSTRAINT chk_superior_talla
        CHECK (talla IN ('XS', 'S', 'M', 'L', 'XL')),

    CONSTRAINT chk_superior_manga
        CHECK (manga IN ('corta', 'larga', 'sin mangas')),

    CONSTRAINT fk_superior_prenda
        FOREIGN KEY (codigo)
        REFERENCES prenda(codigo)
        ON DELETE CASCADE
);


CREATE TABLE prenda_inferior (
    codigo VARCHAR2(7) PRIMARY KEY,
    talla_cintura NUMBER NOT NULL,
    corte VARCHAR2(10) NOT NULL,

    CONSTRAINT chk_inferior_cintura
        CHECK (
            talla_cintura BETWEEN 36 AND 52
            AND talla_cintura = TRUNC(talla_cintura)
        ),

    CONSTRAINT chk_inferior_corte
        CHECK (corte IN ('recto', 'slim', 'holgado')),

    CONSTRAINT fk_inferior_prenda
        FOREIGN KEY (codigo)
        REFERENCES prenda(codigo)
        ON DELETE CASCADE
);
CREATE TABLE cliente (
    id_cliente SERIAL PRIMARY KEY,
    cpf_cliente CHAR(11) UNIQUE NOT NULL,
    nome_cliente VARCHAR(100) NOT NULL,
    telefone_cliente VARCHAR(20),
    email_cliente VARCHAR(100)
);

CREATE TABLE categoria (
    id_categoria SERIAL PRIMARY KEY,
    nome_categoria VARCHAR(50) UNIQUE NOT NULL,
    valor_diaria_cat NUMERIC(10,2) NOT NULL CHECK (valor_diaria_cat > 0),
    valor_multidia_cat NUMERIC(10,2) NOT NULL CHECK (
        valor_multidia_cat > 0 AND valor_multidia_cat <= valor_diaria_cat
    ),
    valor_multa_dia_cat NUMERIC(10,2) NOT NULL CHECK (valor_multa_dia_cat >= 0)
);

CREATE TABLE veiculo (
    id_veiculo SERIAL PRIMARY KEY,
    id_categoria INT NOT NULL,
    placa_veiculo VARCHAR(8) UNIQUE NOT NULL,
    modelo_veiculo VARCHAR(50) NOT NULL,
    marca_veiculo VARCHAR(50) NOT NULL,
    CONSTRAINT fk_veiculo_categoria
        FOREIGN KEY (id_categoria)
        REFERENCES categoria(id_categoria)
);

CREATE TABLE acessorio (
    id_acessorio SERIAL PRIMARY KEY,
    nome_acessorio VARCHAR(50) UNIQUE NOT NULL,
    valor_acessorio NUMERIC(10,2) NOT NULL
        CHECK (valor_acessorio >= 0)
);

CREATE TABLE locacao (
    id_loc SERIAL PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_veiculo INT NOT NULL,
    data_retirada_loc DATE NOT NULL,
    data_prevista_loc DATE NOT NULL,
    data_devolucao_loc DATE,
    valor_loc NUMERIC(10,2) NOT NULL DEFAULT 0
        CHECK (valor_loc >= 0),

    CONSTRAINT fk_locacao_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),

    CONSTRAINT fk_locacao_veiculo
        FOREIGN KEY (id_veiculo)
        REFERENCES veiculo(id_veiculo),

    CONSTRAINT chk_data_prevista
        CHECK (data_prevista_loc >= data_retirada_loc),

    CONSTRAINT chk_data_devolucao
        CHECK (
            data_devolucao_loc IS NULL
            OR data_devolucao_loc >= data_retirada_loc
        )
);

CREATE TABLE pagamento (
    id_pagamento SERIAL PRIMARY KEY,
    id_loc INT UNIQUE NOT NULL,
    data_pagamento DATE NOT NULL,
    valor_pagamento NUMERIC(10,2) NOT NULL
        CHECK (valor_pagamento > 0),
    tipo_pagamento VARCHAR(20) NOT NULL
        CHECK (
            tipo_pagamento IN (
                'PIX',
                'CARTAO_CREDITO',
                'CARTAO_DEBITO',
                'DINHEIRO'
            )
        ),

    CONSTRAINT fk_pagamento_locacao
        FOREIGN KEY (id_loc)
        REFERENCES locacao(id_loc)
);

CREATE TABLE locacao_acessorio (
    id_loc INT NOT NULL,
    id_acessorio INT NOT NULL,

    PRIMARY KEY (id_loc, id_acessorio),

    CONSTRAINT fk_locacao_acessorio_locacao
        FOREIGN KEY (id_loc)
        REFERENCES locacao(id_loc),

    CONSTRAINT fk_locacao_acessorio_acessorio
        FOREIGN KEY (id_acessorio)
        REFERENCES acessorio(id_acessorio)
);

INSERT INTO categoria (
    nome_categoria,
    valor_diaria_cat,
    valor_multidia_cat,
    valor_multa_dia_cat
)
VALUES
    ('Economico', 120.00, 60.00, 60.00),
    ('Sedan', 180.00, 90.00, 90.00),
    ('SUV', 280.00, 140.00, 140.00);

INSERT INTO veiculo (
    id_categoria,
    placa_veiculo,
    modelo_veiculo,
    marca_veiculo
)
VALUES
    (1, 'ABC1234', 'Onix', 'Chevrolet'),
    (2, 'DEF5678', 'Corolla', 'Toyota'),
    (3, 'GHI9012', 'Compass', 'Jeep');

INSERT INTO acessorio (
    nome_acessorio,
    valor_acessorio
)
VALUES
    ('GPS', 30.00),
    ('Cadeirinha infantil', 25.00),
    ('Cobertura total', 80.00);

INSERT INTO cliente (
    cpf_cliente,
    nome_cliente,
    telefone_cliente,
    email_cliente
)
VALUES
    ('11111111111', 'Cliente Exemplo 1', '00000000001', 'cliente1@example.com'),
    ('22222222222', 'Cliente Exemplo 2', '00000000002', 'cliente2@example.com'),
    ('33333333333', 'Cliente Exemplo 3', '00000000003', 'cliente3@example.com'),
    ('44444444444', 'Cliente Exemplo 4', '00000000004', 'cliente4@example.com');

INSERT INTO locacao (
    id_cliente,
    id_veiculo,
    data_retirada_loc,
    data_prevista_loc,
    data_devolucao_loc,
    valor_loc
)
VALUES
    (1, 1, '2026-09-01', '2026-09-05', '2026-09-05', 0),
    (2, 2, '2026-09-03', '2026-09-08', '2026-09-10', 0),
    (1, 3, '2026-10-01', '2026-10-04', '2026-10-04', 0),
    (3, 2, '2026-11-10', '2026-11-20', NULL, 0);

INSERT INTO locacao_acessorio (
    id_loc,
    id_acessorio
)
VALUES
    (1, 1),
    (2, 1),
    (2, 3),
    (3, 2);

-- view
CREATE VIEW vw_relatorio_locacoes AS
SELECT
    l.id_loc,
    cl.nome_cliente,
    cl.cpf_cliente,
    v.placa_veiculo,
    v.modelo_veiculo,
    v.marca_veiculo,
    cat.nome_categoria,
    l.data_retirada_loc,
    l.data_prevista_loc,
    l.data_devolucao_loc,
    l.valor_loc
FROM locacao l
INNER JOIN cliente cl
    ON l.id_cliente = cl.id_cliente
INNER JOIN veiculo v
    ON l.id_veiculo = v.id_veiculo
INNER JOIN categoria cat
    ON v.id_categoria = cat.id_categoria;

-- teste view
SELECT * FROM vw_relatorio_locacoes;

-- function
CREATE OR REPLACE FUNCTION calcular_valor_locacao(p_id_loc INT)
RETURNS NUMERIC(10,2)
LANGUAGE plpgsql
AS $$
DECLARE
    v_valor_diaria NUMERIC(10,2);
    v_valor_multa NUMERIC(10,2);
    v_dias_locacao INT;
    v_dias_atraso INT;
    v_valor_acessorios NUMERIC(10,2);
    v_total NUMERIC(10,2);
    v_data_retirada DATE;
    v_data_prevista DATE;
    v_data_devolucao DATE;
BEGIN
    SELECT
        CASE
            WHEN (data_prevista_loc - data_retirada_loc) >= 7
                THEN cat.valor_multidia_cat
            ELSE cat.valor_diaria_cat
        END,
        cat.valor_multa_dia_cat,
        l.data_retirada_loc,
        l.data_prevista_loc,
        l.data_devolucao_loc
    INTO
        v_valor_diaria,
        v_valor_multa,
        v_data_retirada,
        v_data_prevista,
        v_data_devolucao
    FROM locacao l
    INNER JOIN veiculo v
        ON l.id_veiculo = v.id_veiculo
    INNER JOIN categoria cat
        ON v.id_categoria = cat.id_categoria
    WHERE l.id_loc = p_id_loc;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Locação % não encontrada.', p_id_loc;
    END IF;

    v_dias_locacao := GREATEST(
        v_data_prevista - v_data_retirada, 1
    );

    v_dias_atraso := GREATEST(
        COALESCE(v_data_devolucao, v_data_prevista)
        - v_data_prevista, 0
    );

    SELECT COALESCE(SUM(a.valor_acessorio), 0)
    INTO v_valor_acessorios
    FROM locacao_acessorio la
    INNER JOIN acessorio a
        ON la.id_acessorio = a.id_acessorio
    WHERE la.id_loc = p_id_loc;

    v_total :=
        (v_dias_locacao * v_valor_diaria)
        + (v_dias_atraso * v_valor_multa)
        + v_valor_acessorios;

    RETURN ROUND(v_total, 2);
END;
$$;
-- teste function
SELECT
    id_loc,
    calcular_valor_locacao(id_loc) AS valor_calculado
FROM locacao
ORDER BY id_loc;

-- procedure
CREATE OR REPLACE PROCEDURE registrar_devolucao(
    p_id_loc INT,
    p_data_devolucao DATE
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_data_retirada DATE;
    v_data_devolucao_atual DATE;
BEGIN
    SELECT data_retirada_loc, data_devolucao_loc
    INTO v_data_retirada, v_data_devolucao_atual
    FROM locacao
    WHERE id_loc = p_id_loc;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Locação % não encontrada.', p_id_loc;
    END IF;

    IF p_data_devolucao IS NULL THEN
        RAISE EXCEPTION 'A data de devolução deve ser informada.';
    END IF;

    IF v_data_devolucao_atual IS NOT NULL THEN
        RAISE EXCEPTION 'Esta locação já possui uma devolução registrada.';
    END IF;

    IF p_data_devolucao < v_data_retirada THEN
        RAISE EXCEPTION 'A devolução não pode ocorrer antes da retirada.';
    END IF;

    UPDATE locacao
    SET data_devolucao_loc = p_data_devolucao
    WHERE id_loc = p_id_loc;

    UPDATE locacao
    SET valor_loc = calcular_valor_locacao(p_id_loc)
    WHERE id_loc = p_id_loc;
END;
$$;
-- registrando devolucao
CALL registrar_devolucao(4, '2026-11-22');
-- teste procedure
SELECT
    id_loc,
    data_retirada_loc,
    data_prevista_loc,
    data_devolucao_loc,
    valor_loc
FROM locacao
WHERE id_loc = 4;

-- update
UPDATE locacao
SET valor_loc = calcular_valor_locacao(id_loc)
WHERE data_devolucao_loc IS NOT NULL;
-- teste update
SELECT id_loc, valor_loc
FROM locacao
ORDER BY id_loc;

-- cadastrar pagamento
INSERT INTO pagamento (
    id_loc,
    data_pagamento,
    valor_pagamento,
    tipo_pagamento
)
VALUES
    (1, '2026-09-05', 510.00, 'PIX'),
    (2, '2026-09-10', 1190.00, 'CARTAO_CREDITO'),
    (3, '2026-10-04', 865.00, 'DINHEIRO'),
    (4, '2026-11-22', 1080.00, 'CARTAO_DEBITO');

-- consultar locacoes e pagamentos
SELECT
    l.id_loc,
    c.nome_cliente,
    p.data_pagamento,
    p.valor_pagamento,
    p.tipo_pagamento
FROM locacao l
INNER JOIN cliente c
    ON l.id_cliente = c.id_cliente
INNER JOIN pagamento p
    ON l.id_loc = p.id_loc
ORDER BY l.id_loc;

-- consultar veiculos, categorias + valores diarias
SELECT
    v.modelo_veiculo,
    v.marca_veiculo,
    cat.nome_categoria,
    cat.valor_diaria_cat,
    cat.valor_multidia_cat,
    COUNT(l.id_loc) AS total_locacoes
FROM veiculo v
INNER JOIN categoria cat
    ON v.id_categoria = cat.id_categoria
LEFT JOIN locacao l
    ON v.id_veiculo = l.id_veiculo
GROUP BY
    v.id_veiculo,
    v.modelo_veiculo,
    v.marca_veiculo,
    cat.nome_categoria,
    cat.valor_diaria_cat,
    cat.valor_multidia_cat
ORDER BY total_locacoes DESC;

-- consultar acessorios das locacoes
SELECT
    l.id_loc,
    c.nome_cliente,
    a.nome_acessorio,
    a.valor_acessorio
FROM locacao_acessorio la
INNER JOIN locacao l
    ON la.id_loc = l.id_loc
INNER JOIN cliente c
    ON l.id_cliente = c.id_cliente
INNER JOIN acessorio a
    ON la.id_acessorio = a.id_acessorio
ORDER BY l.id_loc;

-- consulta join, group by, having e order by
SELECT
    c.nome_cliente,
    COUNT(l.id_loc) AS total_locacoes,
    SUM(l.valor_loc) AS total_gasto
FROM cliente c
INNER JOIN locacao l
    ON c.id_cliente = l.id_cliente
WHERE l.data_devolucao_loc IS NOT NULL
GROUP BY
    c.id_cliente,
    c.nome_cliente
HAVING COUNT(l.id_loc) >= 2
ORDER BY total_gasto DESC;

-- teste relatorio
SELECT *
FROM vw_relatorio_locacoes
ORDER BY id_loc;

-- teste cliente sem locacao
SELECT
    c.id_cliente,
    c.nome_cliente,
    COUNT(l.id_loc) AS total_locacoes
FROM cliente c
LEFT JOIN locacao l
    ON c.id_cliente = l.id_cliente
GROUP BY c.id_cliente, c.nome_cliente
ORDER BY c.id_cliente;
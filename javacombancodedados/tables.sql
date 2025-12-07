-- Tabela para a fórmula principal do produto
CREATE TABLE Formula_Principal (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome_produto VARCHAR(255) NOT NULL UNIQUE
);

-- Tabela para os componentes e a hierarquia (BOM)
CREATE TABLE Componente_Formula (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_formula INT NOT NULL,
    nome_componente VARCHAR(255) NOT NULL,
    nome_pai VARCHAR(255), -- Nome do componente pai (NULL para o produto final)
    quantidade_necessaria INT NOT NULL,
    preco_unitario DECIMAL(10, 2) NOT NULL, -- Preço de aquisição
    FOREIGN KEY (id_formula) REFERENCES Formula_Principal(id)
);
// FormulaDAO.java
package br.com.descompila;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FormulaDAO {

    /**
     * Salva a lista completa de componentes de uma fórmula no banco de dados.
     * Retorna o ID da fórmula principal inserida.
     */
    public Long salvarFormula(String nomeProduto, List<ItemFormula> itens) throws Exception {
        String nomePrincipalPadronizado = nomeProduto.toUpperCase().trim();
        // 1. Inserir na tabela Formula_Principal
        String sqlPrincipal = "INSERT INTO Formula_Principal (nome_produto) VALUES (?)";
        Long formulaId = null;

        try (Connection conexao = Conexao.obterConexao();
             PreparedStatement stmtPrincipal = conexao.prepareStatement(sqlPrincipal, Statement.RETURN_GENERATED_KEYS)) {

            stmtPrincipal.setString(1, nomeProduto.toUpperCase().trim());
            stmtPrincipal.executeUpdate();

            // Obter o ID gerado para a fórmula
            try (ResultSet rs = stmtPrincipal.getGeneratedKeys()) {
                if (rs.next()) {
                    formulaId = rs.getLong(1);
                }
            }
        } catch (Exception e) {
            throw new Exception("Erro ao salvar o produto principal da fórmula: " + e.getMessage(), e);
        }

        // 2. Inserir na tabela Componente_Formula
        if (formulaId != null) {
            String sqlComponente = "INSERT INTO Componente_Formula (id_formula, nome_componente, nome_pai, quantidade_necessaria, preco_unitario) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conexao = Conexao.obterConexao();
                 PreparedStatement stmtComponente = conexao.prepareStatement(sqlComponente)) {

                for (ItemFormula item : itens) {
                    stmtComponente.setLong(1, formulaId);
                    stmtComponente.setString(2, item.nome());
                    stmtComponente.setString(3, item.pai());
                    stmtComponente.setInt(4, item.quantidade());
                    
                    // CORREÇÃO: Usando item.preco() em vez de item.precoUnitario()
                    stmtComponente.setDouble(5, item.preco()); 
                    
                    stmtComponente.addBatch(); // Adiciona ao lote para execução eficiente
                }
                stmtComponente.executeBatch();
            } catch (Exception e) {
                // Se falhar aqui, o registro principal deve ser excluído ou gerenciado em transação
                throw new Exception("Erro ao salvar os componentes da fórmula: " + e.getMessage(), e);
            }
        }
        return formulaId;
    }

    /**
     * Busca todos os componentes de uma fórmula pelo ID.
     */
    public List<ItemFormula> buscarFormulaPorId(Long formulaId) throws Exception {
        String sql = "SELECT nome_componente, nome_pai, quantidade_necessaria, preco_unitario FROM Componente_Formula WHERE id_formula = ?";
        List<ItemFormula> itens = new ArrayList<>();

        try (Connection conexao = Conexao.obterConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setLong(1, formulaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ItemFormula item = new ItemFormula(
                        rs.getString("nome_componente"),
                        rs.getString("nome_pai"),
                        rs.getInt("quantidade_necessaria"),
                        rs.getDouble("preco_unitario")
                    );
                    itens.add(item);
                }
            }
        } catch (Exception e) {
            throw new Exception("Erro ao buscar fórmula por ID: " + e.getMessage(), e);
        }
        return itens;
    }
    
    /**
     * Busca todos os nomes e IDs das fórmulas cadastradas.
     */
     public Map<Long, String> buscarTodasFormulas() throws Exception {
        String sql = "SELECT id, nome_produto FROM Formula_Principal ORDER BY nome_produto";
        Map<Long, String> formulas = new HashMap<>();
        
        try (Connection conexao = Conexao.obterConexao();
             Statement stmt = conexao.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                formulas.put(rs.getLong("id"), rs.getString("nome_produto"));
            }
        } catch (Exception e) {
            throw new Exception("Erro ao buscar todas as fórmulas: " + e.getMessage(), e);
        }
        return formulas;
     }

    /**
     * Atualiza o preço de um componente específico no banco de dados.
     */
    public void atualizarPrecoComponente(Long formulaId, String nomeComponente, double novoPreco) throws Exception {
        String sql = "UPDATE Componente_Formula SET preco_unitario = ? WHERE id_formula = ? AND nome_componente = ?";
        
        try (Connection conexao = Conexao.obterConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setDouble(1, novoPreco);
            stmt.setLong(2, formulaId);
            stmt.setString(3, nomeComponente);
            int linhasAfetadas = stmt.executeUpdate();
            
            if (linhasAfetadas == 0) {
                 // Esta exceção é importante para que o Main.java ou serviço saiba que a atualização falhou
                 throw new Exception("Componente '" + nomeComponente + "' não encontrado na fórmula ID " + formulaId + ".");
            }
        } catch (Exception e) {
            throw new Exception("Erro ao atualizar o preço do componente: " + e.getMessage(), e);
        }
    }

    // FormulaDAO.java - Adicione este novo método

public void deletarFormula(Long formulaId) throws Exception {
    // Exclui todos os componentes filhos da tabela Componente_Formula
    String sqlComponentes = "DELETE FROM Componente_Formula WHERE id_formula = ?";
    // Exclui o registro principal da tabela Formula_Principal
    String sqlPrincipal = "DELETE FROM Formula_Principal WHERE id = ?";

    try (Connection conn = Conexao.obterConexao()) {
        conn.setAutoCommit(false); // Inicia a transação para garantir que ambas as operações ocorram ou nenhuma ocorra.

        // 1. Deleta os componentes
        try (PreparedStatement stmtComponentes = conn.prepareStatement(sqlComponentes)) {
            stmtComponentes.setLong(1, formulaId);
            stmtComponentes.executeUpdate();
        }

        // 2. Deleta a fórmula principal
        try (PreparedStatement stmtPrincipal = conn.prepareStatement(sqlPrincipal)) {
            stmtPrincipal.setLong(1, formulaId);
            stmtPrincipal.executeUpdate();
        }

        conn.commit(); // Confirma as operações
    } catch (Exception e) {
        // Não é necessário um conn.rollback() explícito, mas é uma boa prática
        // para garantir que a transação seja desfeita em caso de erro.
        System.err.println("Erro ao deletar fórmula: " + e.getMessage());
        throw new Exception("Erro ao excluir fórmula do banco de dados. Operação desfeita.", e);
    }
}

}
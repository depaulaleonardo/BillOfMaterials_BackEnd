// SistemaBOMApp.java
package br.com.descompila;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;



public class Main {

    private static final FormulaDAO formulaDAO = new FormulaDAO();

    public static void main(String[] args) {
        
        // Simulação de fórmula (para facilitar o cadastro inicial)
        List<ItemFormula> formulaExemplo = Arrays.asList(
            new ItemFormula("Caneta", null, 1, 0.00),     
            new ItemFormula("Tinta", "Caneta", 1, 0.00), 
            new ItemFormula("Pigmento", "Tinta", 1, 0.30),  
            new ItemFormula("Solvente", "Tinta", 1, 0.50),  
            new ItemFormula("Corpo", "Caneta", 1, 0.00), 
            new ItemFormula("Plástico", "Corpo", 1, 0.70), 
            new ItemFormula("Clip", "Corpo", 1, 0.30),
            new ItemFormula("Tampa", "Caneta", 1, 0.70),
            new ItemFormula("Plástico", "Tampa", 1, 0.50),
            new ItemFormula("Vedação", "Tampa", 1, 0.20)    
        );

        /*List<ItemFormula> formulaExemplo2 = Arrays.asList(

            new ItemFormula("Computador", null, 1, 2500.00),
            new ItemFormula("Gabinete", "Computador", 1, 800.00),
            new ItemFormula("Placa-Mãe", "Gabinete", 1, 500.00),
            new ItemFormula("CPU", "Placa-Mãe", 1, 1000.00),
            new ItemFormula("Memória RAM", "Placa-Mãe", 2, 200.00),
            new ItemFormula("Chipset", "Placa-Mãe", 1, 150.00),
            new ItemFormula("Fonte de Alimentação", "Gabinete", 1, 300.00),
            new ItemFormula("Armazenamento", "Gabinete", 1, 0.00),
            new ItemFormula("HDD", "Armazenamento", 1, 250.00),
            new ItemFormula("SSD", "Armazenamento", 1, 400.00),
            new ItemFormula("Monitor", "Computador", 1, 900.00),
            new ItemFormula("Tela LCD", "Monitor", 1, 600.00),
            new ItemFormula("Carcaça", "Monitor", 1, 100.00),
            new ItemFormula("Periféricos", "Computador", 1, 0.00),
            new ItemFormula("Teclado", "Periféricos", 1, 100.00),
            new ItemFormula("Mouse", "Periféricos", 1, 80.00)
        );
        
        List<ItemFormula> formulaExemplo3 = Arrays.asList(
            new ItemFormula("Caderno", null, 1, 0.00),
            new ItemFormula("Capa", "Caderno", 1, 0.00),
            new ItemFormula("Folhas", "Caderno", 1, 0.30),
            new ItemFormula("Espiral", "Caderno", 1, 0.50)
        );

        List<ItemFormula> formulaExemplo4 = Arrays.asList(
            new ItemFormula("Bicicleta", null, 1, 0.00),
            new ItemFormula("Roda", "Bicicleta", 2, 0.00),
            new ItemFormula("Aro", "Roda", 1, 15.00),
            new ItemFormula("Pneu", "Roda", 1, 25.00),
            new ItemFormula("Quadro", "Bicicleta", 1, 50.00),
            new ItemFormula("Guidão", "Bicicleta", 1, 20.00),
            new ItemFormula("Selim", "Bicicleta", 1, 10.00)
        );
        */
        String opcaoStr;
        do {
            opcaoStr = exibirMenuPrincipal();
            if (opcaoStr == null) System.exit(0);

            try {
                int opcao = Integer.parseInt(opcaoStr.split("\\.")[0].trim());
                switch (opcao) {
                    case 1 -> cadastrarNovaFormula(); // Permite CRUD
                    case 2 -> gerenciarFormulaExistente(); // Lógica BOM
                    case 3 -> System.exit(0);
                    default -> JOptionPane.showMessageDialog(null, "Opção inválida!", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Erro na seleção: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } while (true);
    }

    private static String exibirMenuPrincipal() {
        Object[] options = {
            "1. Cadastrar nova Fórmula de Produto",
            "2. Gerenciar Fórmulas (Explosão/Implosão)",
            "3. Sair"
        };
        return (String) JOptionPane.showInputDialog(
            null, 
            "Escolha uma operação (BOM):", 
            "### Sistema de Custo BOM ###", 
            JOptionPane.QUESTION_MESSAGE, 
            null, 
            options, 
            options[0] 
        );
    }

    private static void cadastrarNovaFormula() {
        String inputNomeProduto = JOptionPane.showInputDialog(null, "Nome do Produto Principal (Fórmula):");
        if (inputNomeProduto == null || inputNomeProduto.trim().isEmpty()) return;

        String nomeProdutoPrincipalPadronizado = inputNomeProduto.toUpperCase().trim();

        List<ItemFormula> novaFormula = coletarItensFormula(inputNomeProduto);

        if (novaFormula.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Cadastro cancelado ou nenhum componente inserido", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            //Salvar a nova lista
            // Usa uma fórmula de exemplo para simplificar o cadastro via JOptionPane
            formulaDAO.salvarFormula(inputNomeProduto, novaFormula); 
            JOptionPane.showMessageDialog(null, 
            "Fórmula '" + inputNomeProduto + "' cadastrada com sucesso! (Total de " + (novaFormula.size() - 1) + " componentes)", 
            "Sucesso", 
            JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao cadastrar fórmula: " + e.getMessage(), "Erro DB", JOptionPane.ERROR_MESSAGE);
        }
    }


    private static List<ItemFormula> coletarItensFormula(String nomeProdutoPrincipal){
    String nomePrincipalPadronizado = nomeProdutoPrincipal.toUpperCase().trim();
    List<ItemFormula> itens = new ArrayList<>();
    
    // Adiciona o produto principal como o primeiro item
    itens.add(new ItemFormula(nomePrincipalPadronizado, null, 1,0.00));


    // Variáveis que serão usadas dentro do loop
    String nomePai;
    String nomeComponenteInput; // Variável temporária para a leitura do JOptionPane
    String nomeComponentePadronizado; // Declarada fora para escopo

    do{
        // 1. COLETAR NOME DO NOVO COMPONENTE

        // Lista os produtos/subprodutos já cadastrados para ajudar na definição do PAI
        StringBuilder sb = new StringBuilder("Produtos/Subprodutos disponíveis como PAI:\n");
        itens.stream()
             .map(ItemFormula::nome)
             .forEach(n -> sb.append("- ").append(n).append("\n"));
        sb.append("\nDigite o nome do componente (digite 'fim','cadastrar' ou 'salvar' para registar no Banco de Dados):");

        nomeComponenteInput = JOptionPane.showInputDialog(null, sb.toString());

        if (nomeComponenteInput == null || 
        nomeComponenteInput.equalsIgnoreCase("fim") ||
        nomeComponenteInput.equalsIgnoreCase("cadastrar") ||
        nomeComponenteInput.equalsIgnoreCase("salvar")) {
            break; // Sai do do-while principal
        }


        
        // c) PADRONIZAÇÃO E VALIDAÇÃO DO COMPONENTE
        nomeComponentePadronizado = nomeComponenteInput.toUpperCase().trim();
        if (nomeComponentePadronizado.isEmpty()) continue; // Volta ao início do loop

        // 2. COLETAR O PAI USANDO JCOMBOBOX (somente com itens válidos)
        
        // Cria o array de Strings com os nomes dos itens já cadastrados (itens válidos para PAI)
        Object[] possiveisPai = itens.stream()
                                     .map(ItemFormula::nome)
                                     .toArray();

        // Se a lista estiver vazia (não deve ocorrer após o produto principal ser adicionado, mas por segurança)
        if (possiveisPai.length == 0) continue; 

        // Usa showInputDialog com a lista de opções, criando uma JComboBox
        nomePai = (String) JOptionPane.showInputDialog(
            null,
            "Qual o item PAI de '" + nomeComponentePadronizado + "'?",
            "Seleção de Item PAI",
            JOptionPane.QUESTION_MESSAGE,
            null,
            possiveisPai,
            possiveisPai[0] // Item pré-selecionado
        );

        if(nomePai == null){
            // Usuário clicou em Cancelar/fechar ao selecionar o PAI, ignora este componente
            continue; 
        }

        // Padroniza o PAI selecionado (após a seleção na JComboBox)
        nomePai = nomePai.toUpperCase().trim(); 

        // Removido o loop interno 'do-while' e a validação, pois a JComboBox garante que o PAI é válido.
        
        //3.Coleta QTD e preço
        try {
            String qtdStr = JOptionPane.showInputDialog(null, "Quantidade de '" + nomeComponentePadronizado + "' necessária para 1 unidade de '" + nomePai + "':");
            // Se o usuário clicar em cancelar aqui, lança NumberFormatException
            int quantidade = Integer.parseInt(qtdStr.trim()); 

            String precoStr = JOptionPane.showInputDialog(null, "Preço Unitário de Aquisição (0.0 se for Subproduto):");
            // Se o usuário clicar em cancelar aqui, lança NumberFormatException
            double preco = Double.parseDouble(precoStr.replace(',', '.').trim());

            // 4. Adiciona o Item
            itens.add(new ItemFormula(nomeComponentePadronizado, nomePai.trim(), quantidade, preco));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Quantidade ou Preço inválido. Componente '" + nomeComponentePadronizado + "' ignorado.", "Erro", JOptionPane.ERROR_MESSAGE);
            // Continua para o próximo item
        }
        // Removed the unnecessary 'do { ... } while(true)' for PAI collection
        
    } while (true); // Loop principal para coletar todos os componentes

    return itens;
}

    private static void gerenciarFormulaExistente() {
        try {
            Map<Long, String> formulas = formulaDAO.buscarTodasFormulas();
            if (formulas.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Nenhuma fórmula cadastrada. Use a opção 1 para cadastrar uma.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Object[] options = formulas.entrySet().stream()
                .map(e -> String.format("%d. %s", e.getKey(), e.getValue()))
                .toArray();

            String escolhaStr = (String) JOptionPane.showInputDialog(
                null, 
                "Selecione a Fórmula:", 
                "Gerenciar BOM", 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                options, 
                options[0] 
            );
            if (escolhaStr == null) return;

            Long formulaId = Long.parseLong(escolhaStr.split("\\.")[0].trim());
            String formulaNome = formulas.get(formulaId);
            
            // 1. Buscar a lista de itens e construir o FormulaManager (LÓGICA BOM)
            List<ItemFormula> itens = formulaDAO.buscarFormulaPorId(formulaId);
            FormulaManager manager = new FormulaManager(itens);
            
            menuFormula(formulaId, formulaNome, manager);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar fórmulas: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private static void menuFormula(Long id, String nome, FormulaManager manager) throws Exception {
        String opcaoStr;
        do {
            Object[] options = {
                "1. Exibir Detalhes (Explosão)",
                "2. Simular Produção (Qtd e Valor Aquisição)",
                "3. Atualizar Preço de Componente (Implosão)",
                "4. Excluir Fórmula Permanentemente",
                "5. Voltar ao Menu Principal"
            };
            opcaoStr = (String) JOptionPane.showInputDialog(
                null, 
                "Fórmula: " + nome + " (ID: " + id + ")\nEscolha uma operação:", 
                "Gerenciamento da Fórmula", 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                options, 
                options[0] 
            );
            
            if (opcaoStr == null || opcaoStr.contains("5. Voltar")) return;
            
            int opcao = Integer.parseInt(opcaoStr.split("\\.")[0].trim());
            
            switch (opcao) {
                case 1 -> { // REQUISITO: Exibir detalhes (explosão)
                    manager.exibirExplosao(); 
                    JOptionPane.showMessageDialog(null, "Detalhes da fórmula exibidos no console.", "Resultado", JOptionPane.INFORMATION_MESSAGE);
                }
                case 2 -> simularProducao(manager); // REQUISITO: Simulação
                case 3 -> atualizarPreco(id, manager); // REQUISITO: Atualizar e Implosão
                case 4 ->{
                    deletarFormula(id, nome);
                    return;
                }
            }
        } while (true);
    }
    
    private static void simularProducao(FormulaManager manager) {
        String qtdStr = JOptionPane.showInputDialog(null, "Quantidade de produtos a serem produzidos:");
        if (qtdStr == null) return;
        
        try {
            int quantidade = Integer.parseInt(qtdStr);
            manager.simularProducao(quantidade);
            JOptionPane.showMessageDialog(null, "Simulação de produção exibida no console.", "Resultado", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Quantidade inválida!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private static void atualizarPreco(Long formulaId, FormulaManager manager) {
        String componenteNome = JOptionPane.showInputDialog(null, "Nome do componente a ser atualizado (ex: Pigmento):");
        if (componenteNome == null || componenteNome.trim().isEmpty()) return;

        String precoStr = JOptionPane.showInputDialog(null, "Novo preço de aquisição para " + componenteNome + ":");
        if (precoStr == null) return;
        
        try {
            double novoPreco = Double.parseDouble(precoStr.replace(',', '.'));

            String componenteNomePadronizado = componenteNome.toUpperCase().trim();

            formulaDAO.atualizarPrecoComponente(formulaId, componenteNomePadronizado, novoPreco);
            
            // 1. Atualiza no Banco de Dados
            formulaDAO.atualizarPrecoComponente(formulaId, componenteNome, novoPreco);
            
            // 2. Atualiza a Árvore em Memória (Implosão)
            boolean sucesso = manager.atualizarPrecoComponente(componenteNomePadronizado, novoPreco);
            
            if (sucesso) {
                manager.exibirExplosao(); // Mostra a implosão (custo recalculado)
                JOptionPane.showMessageDialog(null, "Preço do componente e custo do produto remonto (implosão) com sucesso. Resultado no console.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                 JOptionPane.showMessageDialog(null, "Atenção: Atualizado no DB, mas o componente é um subproduto ou não existe na fórmula em memória.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar preço: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Main.java - Adicione este novo método

private static void deletarFormula(Long formulaId, String nomeFormula) {
    int confirmacao = JOptionPane.showConfirmDialog(
        null, 
        "Tem certeza que deseja EXCLUIR permanentemente a fórmula '" + nomeFormula + "' (ID: " + formulaId + ") e todos os seus componentes do banco de dados? Esta ação é IRREVERSÍVEL.", 
        "Confirmação de Exclusão", 
        JOptionPane.YES_NO_OPTION, 
        JOptionPane.WARNING_MESSAGE
    );
    
    if (confirmacao == JOptionPane.YES_OPTION) {
        try {
            formulaDAO.deletarFormula(formulaId);
            JOptionPane.showMessageDialog(
                null, 
                "Fórmula '" + nomeFormula + "' excluída com sucesso do banco de dados.", 
                "Sucesso", 
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null, 
                "ERRO ao deletar fórmula: " + e.getMessage(), 
                "Erro de Banco de Dados", 
                JOptionPane.ERROR_MESSAGE
            );
        }
    } else {
        JOptionPane.showMessageDialog(null, "Exclusão cancelada.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }
}

}

// ---------------------------------------------------------------------------------------------------------------------------------------------------------------------
// NOTA: As classes ItemFormula, TreeNode e FormulaManager (corrigida na resposta anterior) devem estar disponíveis no pacote br.com.descompila.
// ---------------------------------------------------------------------------------------------------------------------------------------------------------------------
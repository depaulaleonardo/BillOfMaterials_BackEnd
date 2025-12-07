// FormulaManager.java
package br.com.descompila;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map; //
import java.util.Queue; //Necessário para a travessia em nível

import javax.swing.JOptionPane; //utilização para travessia em nível

public class FormulaManager {
    
    // Variável para armazenar o nó raiz (o produto final)
    private TreeNode raiz; 
    
    // Cache para acesso rápido a qualquer componente pelo nome
    private final Map<String, TreeNode> cache; 

    // Construtor: Recebe a lista bruta e constrói a árvore hierárquica (BOM)
    public FormulaManager(List<ItemFormula> itens) {
        this.cache = new HashMap<>();
        this.raiz = buildTree(itens);
        if (this.raiz != null){
            this.raiz.recalcularCusto();
        }
    }
    
    // =================================================================
    // Método Auxiliar: CONSTRUÇÃO DA ÁRVORE (Hierarquia)
    // =================================================================
    private TreeNode buildTree(List<ItemFormula> itens) {
        Map<String, TreeNode> nodes = new HashMap<>();
        TreeNode root = null;

        // 1. Cria todos os nós (TreeNode) e preenche o cache
        for (ItemFormula item : itens) {
            TreeNode node = new TreeNode(item);
            nodes.put(item.nome(),node);
            cache.put(item.nome(), node); 
            if (item.pai() == null) {
                root = node;
            }
        }

        // 2. Conecta os nós (estabelece a hierarquia pai-filho)
        for (ItemFormula item : itens) {
            if (item.pai() != null) {
                TreeNode pai = nodes.get(item.pai());
                TreeNode filho = nodes.get(item.nome());
                if (pai != null && filho != null) {
                    pai.addChild(filho);
                }
            }
        }
        return root;
    }

    // =================================================================
    // 1. EXPLOSÃO (Travessia Pré-Ordem)
    // =================================================================
    public void exibirExplosao() {
        if (raiz == null) {
            JOptionPane.showMessageDialog(null,"Fórmula não carregada.");
            return;
        }
        System.out.println("\n--- 1. EXPLOSÃO (Travessia Pré-Ordem) ---");
        travessiaPreOrdem(raiz,0);
        
        // Variável custoFinal definida e formatada corretamente
        String custoFinal = String.format("Custo Total Atual de 1 unidade de %s: R$ %.2f", 
                                          raiz.getItem().nome(), raiz.getCustoUnitarioCalculado());
        System.out.print(custoFinal);
        System.out.println("\n------------------------------------"); // Ajuste de formatação

        JOptionPane.showMessageDialog(null, 
                "Explosão da Estrutura concluída (detalhes no Console).\n" + custoFinal, 
            "Explosão de Produto", JOptionPane.INFORMATION_MESSAGE);
    }

    private void travessiaPreOrdem(TreeNode node, int level){
        String indent = " ".repeat(level * 4); 
        ItemFormula item = node.getItem();

        // Correção: Remove a barra invertida '\\' na quebra de linha.
        System.out.printf("%s[%s] (Pai: %s | Qtd. p/ Pai: %d) | Custo calculado: R$ %.2f\n", // Alterado '\\n' para '\n'
                         indent,
                         item.nome(),
                         item.pai() == null ? "N/A" : item.pai(), // Adicionado o campo Pai
                         item.quantidade(),
                         node.getCustoUnitarioCalculado());

        for (TreeNode componente : node.getChildren()){
            travessiaPreOrdem(componente, level +1);
        }
    }

    // =================================================================
    // 2. TRAVESSIA EM ORDEM (Para fins estruturais)
    // =================================================================

    // CORREÇÃO: Método público 'exibirEmOrdem' deve ser separado do auxiliar 'travessiaEmOrdem'
    public void exibirEmOrdem(){
        if (raiz == null) return;
        System.out.println("\n--- 2. LISTAGEM EM ORDEM (Estrutural) ---");
        travessiaEmOrdem(raiz,0);
        System.out.println("--------------------------------------------");
        JOptionPane.showMessageDialog(null,"Listagem Em Ordem concluída (detalhes no Console).", 
                                     "Travessia Em Ordem", JOptionPane.INFORMATION_MESSAGE);
    }

    private void travessiaEmOrdem(TreeNode node, int level) {
        String indent = " ".repeat(level * 4); // Ajuste de recuo
        ItemFormula item = node.getItem();
        List<TreeNode> children = node.getChildren();
        
        // 1. Visita o PRIMEIRO filho
        if (!children.isEmpty()) {
            travessiaEmOrdem(children.get(0), level + 1);
        }
        
        // 2. Visita o NÓ
        System.out.printf("%s[%d] %s (Custo: R$%.2f)\n",
            indent,
            level + 1,
            item.nome(),
            node.getCustoUnitarioCalculado()
        );

        // 3. Visita os DEMAIS filhos
        for (int i = 1; i < children.size(); i++) {
            travessiaEmOrdem(children.get(i), level + 1);
        }
    }
    
    // =================================================================
    // 3. TRAVESSIA EM NÍVEL (BFS) - Saída no CONSOLE
    // =================================================================
    public void exibirEmNivel() {
        if (raiz == null) return;
        System.out.println("\n--- 3. LISTAGEM POR NÍVEL (BFS) ---");
        
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(raiz); 
        int level = 0;
        
        StringBuilder sb = new StringBuilder(); 
        
        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            sb.append(String.format("\nNível %d: ", level));
            for (int i = 0; i < levelSize; i++) {
                TreeNode node = queue.poll();
                sb.append(String.format("[%s | R$%.2f] ", 
                    node.getItem().nome(),
                    node.getCustoUnitarioCalculado()
                ));
                for (TreeNode child : node.getChildren()) {
                    queue.offer(child);
                }
            }
            level++;
        }
        
        System.out.println(sb.toString()); 
        System.out.println("------------------------------------");
        JOptionPane.showMessageDialog(null, "Listagem Por Nível concluída (detalhes no Console).", "Travessia Em Nível (BFS)", JOptionPane.INFORMATION_MESSAGE);
    }

    // =================================================================
    // 4. IMPLOSÃO (Travessia Pós-Ordem) - Exibe o Resultado no JOptionPane
    // =================================================================
    public void dispararImplosao() {
        if (this.raiz == null) return;
        
        this.raiz.recalcularCusto(); 
        
        String custoFinal = String.format("CUSTO FINAL DO PRODUTO RECALCULADO: R$ %.2f", 
                          this.raiz.getCustoUnitarioCalculado());
        
        System.out.println("\n--- IMPLOSÃO DE CUSTOS (Travessia Pós-Ordem) ---");
        System.out.println(custoFinal);
        JOptionPane.showMessageDialog(null, "Implosão de Custos concluída.\n" + custoFinal, "Custo Recalculado", JOptionPane.INFORMATION_MESSAGE);
    }

    // =================================================================
    // REQUISITO 5: SIMULAÇÃO DE PRODUÇÃO - Exibe o Resultado no JOptionPane
    // =================================================================
    public void simularProducao(int quantidadeDesejada) {
        if(raiz == null) return;

        double custoTotalUnitario = raiz.getCustoUnitarioCalculado();
        double custoTotalProducao = custoTotalUnitario * quantidadeDesejada;

        //Exibição no console 
        System.out.println("\n--- SIMULAÇÃO DE PRODUÇÃO DE " + quantidadeDesejada + " UNIDADES ---");
        System.out.printf("Custo por Unidade de %s: R$ %.2f\n", raiz.getItem().nome(), custoTotalUnitario);
        System.out.printf("Custo Total da Produção: R$ %.2f\n", custoTotalProducao);
        System.out.println("\n--- Necessidades de Aquisição (Itens Folha) ---");

        Map<String, Double> necessidades = new HashMap<>();
        double custoTotalAquisicao = calcularNecessidadeComponentes(raiz, (double)quantidadeDesejada, necessidades);
        
        // Exibição dos detalhes de aquisição no Console
        necessidades.forEach((nome, quantidade) -> {
            TreeNode node = cache.get(nome);
            double preco = (node != null) ? node.getItem().preco() : 0.0;
            double custo = preco * quantidade;
            System.out.printf("  - %s: %.2f unidades (Preço Unit.: R$ %.2f | Custo Total: R$ %.2f)\n", 
                                 nome, quantidade, preco, custo);
        });
        
        System.out.printf("\nCusto Total de Aquisição (Soma das Folhas): R$ %.2f\n", custoTotalAquisicao);
        System.out.println("------------------------------------");

        // Exibição do Resumo no JOptionPane
        String resumo = String.format("Simulação de %d unidades concluída (detalhes no Console):\n" +
                                      "Custo Total de Produção: R$ %.2f\n" +
                                      "Custo Total de Aquisição: R$ %.2f", 
                                      quantidadeDesejada, custoTotalProducao, custoTotalAquisicao);
        JOptionPane.showMessageDialog(null, resumo, "Simulação de Produção", JOptionPane.INFORMATION_MESSAGE);
    }

    // CORREÇÃO: Este método estava DENTRO de simularProducao. Foi movido para o nível da classe.
    private double calcularNecessidadeComponentes(TreeNode node, double multiplicador, Map<String, Double> necessidades) {
        double novaMultiplicacao = multiplicador * node.getItem().quantidade(); 
        double custoNesteNivel = 0.0;

        if (node.getChildren().isEmpty()) {
            necessidades.merge(node.getItem().nome(), novaMultiplicacao, Double::sum); 
            custoNesteNivel = novaMultiplicacao * node.getItem().preco(); 
        } else {
            for (TreeNode componente : node.getChildren()) {
                custoNesteNivel += calcularNecessidadeComponentes(componente, novaMultiplicacao, necessidades);
            }
        }
        return custoNesteNivel;
    }
    
    // =================================================================
    // REQUISITO: ATUALIZE O VALOR DE UM COMPONENTE
    // =================================================================
    public boolean atualizarPrecoComponente(String nomeComponente, double novoPreco) {
        TreeNode node = cache.get(nomeComponente);
        
        if (node != null && node.getChildren().isEmpty()) { 
            // setPrecoUnitario é o setter que você deve ter criado no TreeNode
            node.setPrecoUnitario(novoPreco); 
            dispararImplosao();
            return true;
        } else if (node != null) {
            System.out.printf("Erro: '%s' é um subproduto/conjunto. Seu custo é recalculado (implosão).\n", nomeComponente);
            return false;
        } else {
            System.out.printf("Erro: Componente '%s' não encontrado.\n", nomeComponente);
            return false;
        }
    }
} // Chave de fechamento final correta.
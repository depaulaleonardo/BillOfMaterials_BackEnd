// TreeNode.java
package br.com.descompila;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um nó na Árvore de Fórmulas (BOM).
 * Armazena um ItemFormula, a lista de seus componentes (filhos) e o custo calculado.
 */
public class TreeNode {

    private final ItemFormula item;             // Os dados do item (nome, pai, quantidade, preço)
    private final List<TreeNode> children;      // Lista de componentes (filhos)
    private double custoUnitarioCalculado;      // Custo final deste item (calculado pela Implosão)

    // =================================================================
    // CONSTRUTOR
    // =================================================================
    public TreeNode(ItemFormula item) {
        this.item = item;
        this.children = new ArrayList<>();
        // Inicializa o custo com o preço de aquisição (se for folha)
        // Se for subproduto, o preço geralmente é 0.0, e será recalculado.
        this.custoUnitarioCalculado = item.preco(); // Utiliza o preco() do ItemFormula
    }

    // =================================================================
    // MÉTODOS DE ESTRUTURA (Árvore)
    // =================================================================
    public void addChild(TreeNode child) {
        this.children.add(child);
    }

    // =================================================================
    // MÉTODOS DE CÁLCULO DE CUSTO
    // =================================================================

    /**
     * Calcula recursivamente o custo do nó (Implosão - Travessia Pós-Ordem).
     * Soma o custo dos filhos (recursivamente) multiplicado pela quantidade,
     * mais o preço de aquisição/custo fixo próprio do nó.
     */
    public double recalcularCusto() {
        double custoComponentes = 0.0;
        
        // 1. Visita os filhos recursivamente (Calcula o custo interno dos componentes primeiro)
        for (TreeNode child : this.children) {
            // Recalcula o custo do filho e o multiplica pela quantidade que o PAI precisa.
            custoComponentes += child.recalcularCusto() * child.getItem().quantidade();
        }

        // 2. Visita o NÓ: Soma o custo dos componentes mais o preço de aquisição/custo fixo do próprio item.
        this.custoUnitarioCalculado = custoComponentes + this.item.preco();
        
        return this.custoUnitarioCalculado;
    }

    /**
     * Atualiza o preço unitário do item (usado apenas em itens folha - matéria-prima).
     * Este método é chamado pelo FormulaManager.
     * OBS: Exige que ItemFormula tenha o método setPreco(double).
     */
    public void setPrecoUnitario(double novoPreco) {
        // 1. Atualiza o preço no objeto de dados ItemFormula
        this.item.setPreco(novoPreco); 
        
        // 2. Atualiza o custo calculado deste nó, antes de disparar a implosão completa.
        this.custoUnitarioCalculado = novoPreco; 
    }

    // =================================================================
    // GETTERS
    // =================================================================
    
    public ItemFormula getItem() {
        return item;
    }

    public List<TreeNode> getChildren() {
        return children;
    }

    public double getCustoUnitarioCalculado() {
        return custoUnitarioCalculado;
    }
}

// ItemFormula.java
package br.com.descompila;

/**
 * Classe de dados para armazenar as informações de um componente na fórmula.
 * Assume-se que 'preco' é o preço de aquisição (custo) da matéria-prima.
 */
public class ItemFormula {
    
    private final String nome;      
    private final String pai;       
    private final int quantidade;   
    private double preco;           // O campo de custo que será atualizado

    // =================================================================
    // CONSTRUTOR
    // =================================================================
    public ItemFormula(String nome, String pai, int quantidade, double preco) {
        this.nome = nome;
        this.pai = pai;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    // =================================================================
    // GETTERS (Métodos exigidos pelo FormulaManager e TreeNode)
    // =================================================================
    
    public String nome() {
        return nome;
    }

    public String pai() {
        return pai;
    }

    public int quantidade() {
        return quantidade;
    }

    /**
     * Getter para o preço de aquisição. 
     * Resolve o erro 'method preco() is undefined'.
     */
    public double preco() {
        return preco;
    }

    // =================================================================
    // SETTER (Método exigido para a Implosão)
    // =================================================================
    
    /**
     * Setter para atualizar o preço de aquisição. 
     * Resolve o erro 'method setPreco(double) is undefined'.
     */
    public void setPreco(double novoPreco) {
        this.preco = novoPreco;
    }
    
    // Opcional: toString()
    @Override
    public String toString() {
        return "ItemFormula{" +
                "nome='" + nome + '\'' +
                ", pai='" + pai + '\'' +
                ", quantidade=" + quantidade +
                ", preco=" + preco +
                '}';
    }
}
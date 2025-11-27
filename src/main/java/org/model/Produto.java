package org.model;

public class Produto {
    private Long codigo;
    private String nome;
    private String descricao;
    private Double valor;
    private Integer estoque;

    // NOVO: Atributo para representar a Categoria do Produto
    private Categoria categoria;

    // Construtor vazio (sem alterações)
    public Produto() {
    }

    // Construtor foi atualizado para incluir a Categoria
    public Produto(Long codigo, String nome, String descricao, Double valor, Integer estoque, Categoria categoria) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.estoque = estoque;
        this.categoria = categoria; // NOVO
    }

    // Construtor antigo (mantido para compatibilidade, se necessário)
    public Produto(String nome, String descricao, Double valor, Integer estoque) {
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.estoque = estoque;
    }

    // Getters e Setters
    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }

    // NOVO: Getter e Setter para a Categoria
    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
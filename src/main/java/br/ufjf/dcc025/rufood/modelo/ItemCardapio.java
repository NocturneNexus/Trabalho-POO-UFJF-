/* Estêvão Incerti Almeida - 202565027AC */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;

public class ItemCardapio {
    private String id;
    private String idRestaurante;
    private String nome;
    private String descricao;
    private double preco;
    private String secao;
    private boolean disponivel;
    private boolean pratoDoDia;

    public ItemCardapio(
            String id,
            String idRestaurante,
            String nome,
            String descricao,
            double preco,
            String secao,
            boolean disponivel,
            boolean pratoDoDia
    ) throws DadoInvalidoException {
        if (id == null || id.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do item e obrigatorio.");
        }
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O restaurante do item e obrigatorio.");
        }
        if (preco < 0) {
            throw new DadoInvalidoException("O preco do item nao pode ser negativo.");
        }
        this.id = id.trim();
        this.idRestaurante = idRestaurante.trim();
        setNome(nome);
        setDescricao(descricao);
        this.preco = preco;
        setSecao(secao);
        this.disponivel = disponivel;
        this.pratoDoDia = pratoDoDia;
    }

    private void validarTextoSemSeparadores(String valor) throws DadoInvalidoException {
        if (valor != null && (valor.contains(";") || valor.contains(",") || valor.contains("|"))) {
            throw new DadoInvalidoException("O texto nao pode conter ; , ou |.");
        }
    }

    public String getId() {
        return id;
    }

    public String getIdRestaurante() {
        return idRestaurante;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws DadoInvalidoException {
        validarTextoSemSeparadores(nome);
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadoInvalidoException("O nome do item e obrigatorio.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) throws DadoInvalidoException {
        validarTextoSemSeparadores(descricao);
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) throws DadoInvalidoException {
        if (preco < 0) {
            throw new DadoInvalidoException("O preco do item nao pode ser negativo.");
        }
        this.preco = preco;
    }

    public String getSecao() {
        return secao;
    }

    public void setSecao(String secao) throws DadoInvalidoException {
        validarTextoSemSeparadores(secao);
        if (secao == null || secao.trim().isEmpty()) {
            throw new DadoInvalidoException("A secao do item e obrigatoria.");
        }
        this.secao = secao.trim();
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public boolean isPratoDoDia() {
        return pratoDoDia;
    }

    public void setPratoDoDia(boolean pratoDoDia) {
        this.pratoDoDia = pratoDoDia;
    }
}
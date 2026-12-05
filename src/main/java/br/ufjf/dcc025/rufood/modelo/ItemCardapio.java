/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.util.Objects;
import java.util.UUID;

public class ItemCardapio {
    private String id;
    private String idRestaurante;
    private String nome;
    private String descricao;
    private double preco;
    private String secao;
    private boolean disponivel;
    private boolean pratoDoDia;

    public ItemCardapio(String id, String idRestaurante, String nome, String descricao, double preco, String secao, boolean disponivel, boolean pratoDoDia) throws DadoInvalidoException {
        if (id == null || id.trim().isEmpty()) {
            this.id = UUID.randomUUID().toString();
        } else {
            this.id = id.trim();
        }
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O restaurante do item e obrigatorio.");
        }
        this.idRestaurante = idRestaurante.trim();
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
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
        if (nome == null || nome.trim().length() <= 1) {
            throw new DadoInvalidoException("O nome do item deve ter mais de um caractere.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) throws DadoInvalidoException {
        validarTextoSemSeparadores(descricao);
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new DadoInvalidoException("A descricao do item e obrigatoria.");
        }
        this.descricao = descricao.trim();
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) throws DadoInvalidoException {
        if (preco <= 0) {
            throw new DadoInvalidoException("O preco do item deve ser positivo.");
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

    @Override
    public String toString() {
        return nome + " - R$ " + String.format("%.2f", preco);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ItemCardapio outro)) {
            return false;
        }
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
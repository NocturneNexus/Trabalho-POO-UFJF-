/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;

public class Endereco {
    private String descricao;
    private int x;
    private int y;

    public Endereco(String descricao, int x, int y) throws DadoInvalidoException {
        setDescricao(descricao);
        setX(x);
        setY(y);
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) throws DadoInvalidoException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new DadoInvalidoException("A descricao do endereco e obrigatoria.");
        }
        if (descricao.contains(";")) {
            throw new DadoInvalidoException("A descricao do endereco nao pode conter ;.");
        }
        this.descricao = descricao.trim();
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    @Override
    public String toString() {
        return descricao + " (" + x + ", " + y + ")";
    }
}
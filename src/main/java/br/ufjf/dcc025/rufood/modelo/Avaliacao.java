/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;

public class Avaliacao {
    private String idAvaliado;
    private String idPedido;
    private int estrelas;

    public Avaliacao(String idAvaliado, String idPedido, int estrelas) throws DadoInvalidoException {
        if (idAvaliado == null || idAvaliado.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do avaliado e obrigatorio.");
        }
        if (idPedido == null || idPedido.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do pedido e obrigatorio.");
        }
        if (estrelas < 1 || estrelas > 5) {
            throw new DadoInvalidoException("A avaliacao deve ter entre 1 e 5 estrelas.");
        }
        this.idAvaliado = idAvaliado.trim();
        this.idPedido = idPedido.trim();
        this.estrelas = estrelas;
    }

    public String getIdAvaliado() {
        return idAvaliado;
    }

    public String getIdPedido() {
        return idPedido;
    }

    public int getEstrelas() {
        return estrelas;
    }

    @Override
    public String toString() {
        return estrelas + " estrelas (pedido " + idPedido + ")";
    }
}
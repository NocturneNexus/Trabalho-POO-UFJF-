/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.ItemPedido;
import br.ufjf.dcc025.rufood.modelo.Pedido;

public class FreteServico {

    private static final double FRETE_BASE = 5.00;

    private static final double VALOR_POR_KM = 1.50;

    public int calcularDistancia(Endereco origem, Endereco destino) throws DadoInvalidoException {
        if (origem == null || destino == null) {
            throw new DadoInvalidoException("Endereco de origem e destino sao obrigatorios.");
        }

        return Math.abs(origem.getX() - destino.getX())
                + Math.abs(origem.getY() - destino.getY());
    }

    public double calcularFrete(int distancia) throws DadoInvalidoException {
        if (distancia < 0) {
            throw new DadoInvalidoException("A distancia nao pode ser negativa.");
        }

        return FRETE_BASE + VALOR_POR_KM * distancia;
    }

    public double calcularFrete(Endereco origem, Endereco destino) throws DadoInvalidoException {
        return calcularFrete(calcularDistancia(origem, destino));
    }

    public int calcularVolume(Pedido pedido) {
        int volume = 0;

        for (ItemPedido item : pedido.getItens()) {
            volume += item.getQuantidade();
        }

        return volume;
    }
}
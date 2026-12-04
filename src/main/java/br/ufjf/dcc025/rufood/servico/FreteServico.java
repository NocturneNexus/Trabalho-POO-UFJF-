/* Autor - Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.ItemPedido;
import br.ufjf.dcc025.rufood.modelo.Pedido;

/**
 * Reúne os cálculos de entrega: distância, frete e volume do pedido.
 */
public class FreteServico {

    // Valor fixo cobrado em toda entrega, em reais
    private static final double FRETE_BASE = 5.00;

    // Valor adicional por quilômetro percorrido, em reais
    private static final double VALOR_POR_KM = 1.50;

    /**
     * Calcula a distância, em km, entre dois endereços: |x1 - x2| + |y1 - y2|.
     *
     * @param origem  endereço do restaurante
     * @param destino endereço do cliente
     * @return distância em quilômetros
     * @throws DadoInvalidoException se algum dos endereços for nulo
     */
    public int calcularDistancia(Endereco origem, Endereco destino) throws DadoInvalidoException {
        if (origem == null || destino == null) {
            throw new DadoInvalidoException("Endereco de origem e destino sao obrigatorios.");
        }

        return Math.abs(origem.getX() - destino.getX())
                + Math.abs(origem.getY() - destino.getY());
    }

    /**
     * Calcula o frete a partir de uma distância já conhecida.
     *
     * @param distancia distância em quilômetros
     * @return valor do frete em reais
     * @throws DadoInvalidoException se a distância for negativa
     */
    public double calcularFrete(int distancia) throws DadoInvalidoException {
        if (distancia < 0) {
            throw new DadoInvalidoException("A distancia nao pode ser negativa.");
        }

        return FRETE_BASE + VALOR_POR_KM * distancia;
    }

    /**
     * Calcula o frete diretamente a partir dos endereços (sobrecarga).
     *
     * @param origem  endereço do restaurante
     * @param destino endereço do cliente
     * @return valor do frete em reais
     * @throws DadoInvalidoException se algum dos endereços for nulo
     */
    public double calcularFrete(Endereco origem, Endereco destino) throws DadoInvalidoException {
        return calcularFrete(calcularDistancia(origem, destino));
    }

    /**
     * Calcula o volume do pedido, ou seja, a quantidade total de itens.
     *
     * @param pedido pedido a ser medido
     * @return soma das quantidades de todos os itens
     */
    public int calcularVolume(Pedido pedido) {
        int volume = 0;

        // Soma a quantidade de cada item, e não apenas o número de linhas do pedido
        for (ItemPedido item : pedido.getItens()) {
            volume += item.getQuantidade();
        }

        return volume;
    }
}
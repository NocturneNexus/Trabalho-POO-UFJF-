/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Avaliacao;
import br.ufjf.dcc025.rufood.modelo.Avaliavel;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.repositorio.AvaliacaoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;

public class AvaliacaoServico {
    private final Repositorio<Avaliacao> avaliacaoRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;

    public AvaliacaoServico() {
        this.avaliacaoRepositorio = new AvaliacaoRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
    }

    public Avaliacao avaliarRestaurante(String idCliente, String idPedido, int estrelas)
            throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        Pedido pedido = buscarPedidoEntregue(idCliente, idPedido);
        return registrar(pedido.getRestaurante().getId(), pedido.getId(), estrelas,
                "O restaurante ja foi avaliado neste pedido.");
    }

    public Avaliacao avaliarMotoboy(String idCliente, String idPedido, int estrelas)
            throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        Pedido pedido = buscarPedidoEntregue(idCliente, idPedido);
        if (pedido.getMotoboy() == null) {
            throw new SituacaoInvalidaException("Este pedido nao tem motoboy para avaliar.");
        }
        return registrar(pedido.getMotoboy().getId(), pedido.getId(), estrelas,
                "O motoboy ja foi avaliado neste pedido.");
    }

    public void carregarAvaliacoes(Avaliavel avaliavel, String idAvaliado) throws PersistenciaException {
        for (Avaliacao avaliacao : avaliacaoRepositorio.listarTodos()) {
            if (avaliacao.getIdAvaliado().equals(idAvaliado)) {
                avaliavel.adicionarAvaliacao(avaliacao);
            }
        }
    }

    private Avaliacao registrar(String idAvaliado, String idPedido, int estrelas, String mensagemRepetida)
            throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        if (avaliacaoRepositorio.buscarPorId(AvaliacaoRepositorio.chave(idAvaliado, idPedido)) != null) {
            throw new SituacaoInvalidaException(mensagemRepetida);
        }
        Avaliacao avaliacao = new Avaliacao(idAvaliado, idPedido, estrelas);
        avaliacaoRepositorio.salvar(avaliacao);
        return avaliacao;
    }

    private Pedido buscarPedidoEntregue(String idCliente, String idPedido)
            throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        if (idCliente == null || idCliente.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do cliente e obrigatorio.");
        }
        if (idPedido == null || idPedido.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do pedido e obrigatorio.");
        }
        Pedido pedido = pedidoRepositorio.buscarPorId(idPedido.trim());
        if (pedido == null) {
            throw new DadoInvalidoException("Pedido nao encontrado.");
        }
        if (!pedido.getCliente().getId().equals(idCliente.trim())) {
            throw new DadoInvalidoException("Este pedido nao pertence a este cliente.");
        }
        if (pedido.getSituacao() != SituacaoPedido.ENTREGUE) {
            throw new SituacaoInvalidaException("A avaliacao so pode ser feita depois da entrega.");
        }
        return pedido;
    }
}

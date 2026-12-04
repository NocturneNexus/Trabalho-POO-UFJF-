/* Autor - Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.CodigoEntregaInvalidoException;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.repositorio.MotoboyRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Regras das entregas: pedidos disponíveis, aceite, finalização e extrato.
 * O motoboy assume o pedido em EM_PREPARO; a mudança para EM_ENTREGA
 * (saída do pedido) é feita pelo restaurante.
 */
public class EntregaServico {
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Motoboy> motoboyRepositorio;
    private final FreteServico freteServico;

    public EntregaServico() {
        this.pedidoRepositorio = new PedidoRepositorio();
        this.motoboyRepositorio = new MotoboyRepositorio();
        this.freteServico = new FreteServico();
    }

    // Permite informar outros repositórios (útil em testes)
    public EntregaServico(Repositorio<Pedido> pedidoRepositorio, Repositorio<Motoboy> motoboyRepositorio) throws DadoInvalidoException {
        if (pedidoRepositorio == null || motoboyRepositorio == null) {
            throw new DadoInvalidoException("Os repositorios sao obrigatorios.");
        }
        this.pedidoRepositorio = pedidoRepositorio;
        this.motoboyRepositorio = motoboyRepositorio;
        this.freteServico = new FreteServico();
    }

    // Pedidos sem motoboy que atendem às preferências de quem está consultando
    public List<Pedido> listarPedidosDisponiveis(String idMotoboy)
            throws DadoInvalidoException, PersistenciaException, SituacaoInvalidaException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);
        validarDisponibilidade(motoboy);

        List<Pedido> disponiveis = new ArrayList<>();
        for (Pedido pedido : pedidoRepositorio.listarTodos()) {
            if (pedido.getSituacao() == SituacaoPedido.EM_PREPARO
                    && pedido.getMotoboy() == null
                    && atendePreferencias(motoboy, pedido)) {
                disponiveis.add(pedido);
            }
        }
        return disponiveis;
    }

    public void assumirPedido(String idMotoboy, String idPedido)
            throws DadoInvalidoException, PersistenciaException, SituacaoInvalidaException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);
        validarDisponibilidade(motoboy);

        // Relê o arquivo, pois outro motoboy pode ter assumido depois da listagem
        Pedido pedido = buscarPedidoObrigatorio(idPedido);
        if (pedido.getMotoboy() != null) {
            throw new SituacaoInvalidaException("Este pedido ja foi assumido por outro motoboy.");
        }
        if (pedido.getSituacao() != SituacaoPedido.EM_PREPARO) {
            throw new SituacaoInvalidaException("Este pedido nao esta disponivel para entrega.");
        }
        if (!atendePreferencias(motoboy, pedido)) {
            throw new SituacaoInvalidaException("Este pedido nao atende as suas preferencias de frete ou volume.");
        }

        pedido.setMotoboy(motoboy);
        pedidoRepositorio.salvar(pedido);
    }

    // A entrega só é concluída com o código que o cliente informa ao motoboy
    public void finalizarEntrega(String idMotoboy, String idPedido, String codigoInformado)
            throws DadoInvalidoException, PersistenciaException, SituacaoInvalidaException,
            CodigoEntregaInvalidoException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);
        Pedido pedido = buscarPedidoObrigatorio(idPedido);

        if (!pertenceAo(pedido, motoboy)) {
            throw new SituacaoInvalidaException("Este pedido nao foi assumido por voce.");
        }
        if (pedido.getSituacao() != SituacaoPedido.EM_ENTREGA) {
            throw new SituacaoInvalidaException("Somente pedidos em entrega podem ser finalizados.");
        }
        if (codigoInformado == null || !codigoInformado.trim().equals(pedido.getCodigoEntrega())) {
            throw new CodigoEntregaInvalidoException("Codigo de entrega incorreto.");
        }

        pedido.setSituacao(SituacaoPedido.ENTREGUE);
        pedidoRepositorio.salvar(pedido);
    }

    // Pedidos do motoboy, com os que estão em entrega no topo (notificação)
    public List<Pedido> listarMeusPedidos(String idMotoboy) throws DadoInvalidoException, PersistenciaException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);

        List<Pedido> meusPedidos = new ArrayList<>();
        for (Pedido pedido : pedidoRepositorio.listarTodos()) {
            if (pertenceAo(pedido, motoboy)) {
                meusPedidos.add(pedido);
            }
        }
        // false vem antes de true, então EM_ENTREGA fica primeiro
        meusPedidos.sort(Comparator.comparing((Pedido p) -> p.getSituacao() != SituacaoPedido.EM_ENTREGA));
        return meusPedidos;
    }

    // Extrato: apenas as entregas já concluídas
    public List<Pedido> listarExtrato(String idMotoboy) throws DadoInvalidoException, PersistenciaException {
        List<Pedido> extrato = new ArrayList<>();
        for (Pedido pedido : listarMeusPedidos(idMotoboy)) {
            if (pedido.getSituacao() == SituacaoPedido.ENTREGUE) {
                extrato.add(pedido);
            }
        }
        return extrato;
    }

    public double calcularTotalGanho(List<Pedido> entregas) {
        double total = 0.0;
        if (entregas != null) {
            for (Pedido pedido : entregas) {
                total += pedido.getFrete() + pedido.getGorjeta();
            }
        }
        return total;
    }

    // O volume máximo é verificado pedido a pedido
    private boolean atendePreferencias(Motoboy motoboy, Pedido pedido) {
        return pedido.getFrete() >= motoboy.getFreteMinimo()
                && freteServico.calcularVolume(pedido) <= motoboy.getVolumeMaximo();
    }

    // Compara pelo id, porque o pedido guarda uma cópia do motoboy
    private boolean pertenceAo(Pedido pedido, Motoboy motoboy) {
        return pedido.getMotoboy() != null && motoboy.getId().equals(pedido.getMotoboy().getId());
    }

    private void validarDisponibilidade(Motoboy motoboy) throws SituacaoInvalidaException {
        if (!motoboy.isDisponivel()) {
            throw new SituacaoInvalidaException("Voce esta indisponivel para entregas.");
        }
    }

    private Motoboy buscarMotoboyObrigatorio(String idMotoboy) throws DadoInvalidoException, PersistenciaException {
        if (idMotoboy == null || idMotoboy.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do motoboy e obrigatorio.");
        }
        Motoboy motoboy = motoboyRepositorio.buscarPorId(idMotoboy.trim());
        if (motoboy == null) {
            throw new DadoInvalidoException("Motoboy nao encontrado.");
        }
        return motoboy;
    }

    private Pedido buscarPedidoObrigatorio(String idPedido) throws DadoInvalidoException, PersistenciaException {
        if (idPedido == null || idPedido.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do pedido e obrigatorio.");
        }
        Pedido pedido = pedidoRepositorio.buscarPorId(idPedido.trim());
        if (pedido == null) {
            throw new DadoInvalidoException("Pedido nao encontrado.");
        }
        return pedido;
    }
}
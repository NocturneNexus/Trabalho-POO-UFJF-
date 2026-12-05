/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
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
import java.util.List;

public class EntregaServico {
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Motoboy> motoboyRepositorio;
    private final FreteServico freteServico;

    public EntregaServico() {
        this.pedidoRepositorio = new PedidoRepositorio();
        this.motoboyRepositorio = new MotoboyRepositorio();
        this.freteServico = new FreteServico();
    }

    public EntregaServico(Repositorio<Pedido> pedidoRepositorio, Repositorio<Motoboy> motoboyRepositorio) throws DadoInvalidoException {
        if (pedidoRepositorio == null || motoboyRepositorio == null) {
            throw new DadoInvalidoException("Os repositorios sao obrigatorios.");
        }
        this.pedidoRepositorio = pedidoRepositorio;
        this.motoboyRepositorio = motoboyRepositorio;
        this.freteServico = new FreteServico();
    }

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

    public List<Pedido> listarMeusPedidos(String idMotoboy) throws DadoInvalidoException, PersistenciaException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);

        List<Pedido> emEntrega = new ArrayList<>();
        List<Pedido> demais = new ArrayList<>();
        for (Pedido pedido : pedidoRepositorio.listarTodos()) {
            if (pertenceAo(pedido, motoboy)) {
                if (pedido.getSituacao() == SituacaoPedido.EM_ENTREGA) {
                    emEntrega.add(pedido);
                } else {
                    demais.add(pedido);
                }
            }
        }
        List<Pedido> meusPedidos = new ArrayList<>(emEntrega);
        meusPedidos.addAll(demais);
        return meusPedidos;
    }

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
                total += calcularGanho(pedido);
            }
        }
        return total;
    }

    public double calcularGanho(Pedido pedido) {
        return pedido.getFrete() + pedido.getGorjeta();
    }

    private boolean atendePreferencias(Motoboy motoboy, Pedido pedido) {
        return pedido.getFrete() >= motoboy.getFreteMinimo()
                && freteServico.calcularVolume(pedido) <= motoboy.getVolumeMaximo();
    }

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
/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Cupom;
import br.ufjf.dcc025.rufood.modelo.ItemPedido;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.repositorio.ClienteRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import java.util.ArrayList;
import java.util.List;

public class PedidoRestauranteServico {
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Cliente> clienteRepositorio;
    private final CupomServico cupomServico;

    public PedidoRestauranteServico() throws DadoInvalidoException {
        this.pedidoRepositorio = new PedidoRepositorio();
        this.clienteRepositorio = new ClienteRepositorio();
        this.cupomServico = new CupomServico();
    }

    public PedidoRestauranteServico(
            Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Cliente> clienteRepositorio,
            CupomServico cupomServico
    ) throws DadoInvalidoException {
        if (pedidoRepositorio == null || clienteRepositorio == null || cupomServico == null) {
            throw new DadoInvalidoException("As dependencias do servico de pedidos sao obrigatorias.");
        }
        this.pedidoRepositorio = pedidoRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.cupomServico = cupomServico;
    }

    public List<Pedido> listarPedidosRecebidos(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do restaurante e obrigatorio.");
        }
        List<Pedido> todos = pedidoRepositorio.listarTodos();
        List<Pedido> pendentes = new ArrayList<>();
        List<Pedido> demais = new ArrayList<>();
        for (Pedido pedido : todos) {
            if (pedido.getRestaurante() != null && idRestaurante.trim().equals(pedido.getRestaurante().getId())) {
                if (pedido.getSituacao() == SituacaoPedido.AGUARDANDO_ACEITE
                        || (pedido.getSituacao() == SituacaoPedido.EM_PREPARO && pedido.getMotoboy() != null)) {
                    pendentes.add(pedido);
                } else {
                    demais.add(pedido);
                }
            }
        }
        List<Pedido> ordenados = new ArrayList<>();
        ordenados.addAll(pendentes);
        ordenados.addAll(demais);
        return ordenados;
    }

    public void aceitarPedido(String idPedido) throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        Pedido pedido = buscarPedidoObrigatorio(idPedido);
        if (pedido.getSituacao() != SituacaoPedido.AGUARDANDO_ACEITE) {
            throw new SituacaoInvalidaException("Apenas pedidos aguardando aceite podem ser aceitos.");
        }
        pedido.setSituacao(SituacaoPedido.EM_PREPARO);
        pedidoRepositorio.salvar(pedido);
    }

    public void recusarPedido(String idPedido) throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        Pedido pedido = buscarPedidoObrigatorio(idPedido);
        if (pedido.getSituacao() != SituacaoPedido.AGUARDANDO_ACEITE) {
            throw new SituacaoInvalidaException("Apenas pedidos aguardando aceite podem ser recusados.");
        }
        if (pedido.getCliente() == null || pedido.getCliente().getId() == null || pedido.getCliente().getId().trim().isEmpty()) {
            throw new DadoInvalidoException("Cliente do pedido nao encontrado.");
        }
        Cliente cliente = clienteRepositorio.buscarPorId(pedido.getCliente().getId().trim());
        if (cliente == null) {
            throw new DadoInvalidoException("Cliente do pedido nao encontrado.");
        }
        double valorEstorno = calcularValorTotalPedido(pedido);
        if (valorEstorno > 0) {
            cliente.setSaldo(cliente.getSaldo() + valorEstorno);
        }
        clienteRepositorio.salvar(cliente);
        pedido.setSituacao(SituacaoPedido.RECUSADO);
        pedidoRepositorio.salvar(pedido);
    }

    public void iniciarEntregaPedido(String idPedido) throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        Pedido pedido = buscarPedidoObrigatorio(idPedido);
        if (pedido.getSituacao() != SituacaoPedido.EM_PREPARO) {
            throw new SituacaoInvalidaException("Apenas pedidos em preparo podem sair para entrega.");
        }
        if (pedido.getMotoboy() == null) {
            throw new SituacaoInvalidaException("O pedido ainda nao tem motoboy.");
        }
        pedido.setSituacao(SituacaoPedido.EM_ENTREGA);
        pedidoRepositorio.salvar(pedido);
    }

    public void alterarSituacao(String idPedido, SituacaoPedido novaSituacao) throws DadoInvalidoException, SituacaoInvalidaException, PersistenciaException {
        if (novaSituacao == null) {
            throw new DadoInvalidoException("A nova situacao e obrigatoria.");
        }
        Pedido pedido = buscarPedidoObrigatorio(idPedido);
        SituacaoPedido atual = pedido.getSituacao();
        if (atual == SituacaoPedido.AGUARDANDO_ACEITE && novaSituacao == SituacaoPedido.EM_PREPARO) {
            pedido.setSituacao(SituacaoPedido.EM_PREPARO);
        } else if (atual == SituacaoPedido.AGUARDANDO_ACEITE && novaSituacao == SituacaoPedido.RECUSADO) {
            recusarPedido(idPedido);
            return;
        } else if (atual == SituacaoPedido.EM_PREPARO && novaSituacao == SituacaoPedido.EM_ENTREGA) {
            if (pedido.getMotoboy() == null) {
                throw new SituacaoInvalidaException("O pedido ainda nao tem motoboy.");
            }
            pedido.setSituacao(SituacaoPedido.EM_ENTREGA);
        } else {
            throw new SituacaoInvalidaException("Transicao de situacao nao permitida para o restaurante.");
        }
        pedidoRepositorio.salvar(pedido);
    }

    public double calcularValorTotalPedido(Pedido pedido) {
        if (pedido == null) {
            return 0.0;
        }
        double subtotal = 0.0;
        if (pedido.getItens() != null) {
            for (ItemPedido itemPedido : pedido.getItens()) {
                if (itemPedido != null && itemPedido.getItem() != null) {
                    subtotal += itemPedido.getItem().getPreco() * itemPedido.getQuantidade();
                }
            }
        }
        Cupom cupom = pedido.getCupom();
        double desconto = cupomServico.calcularDesconto(cupom, subtotal);
        double valorItensLiquido = Math.max(0.0, subtotal - desconto);
        return valorItensLiquido + pedido.getFrete();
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
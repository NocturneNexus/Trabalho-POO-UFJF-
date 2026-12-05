/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.CupomInvalidoException;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.RestauranteIndisponivelException;
import br.ufjf.dcc025.rufood.excecao.SaldoInsuficienteException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Cupom;
import br.ufjf.dcc025.rufood.modelo.ItemCardapio;
import br.ufjf.dcc025.rufood.modelo.ItemPedido;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.repositorio.ClienteRepositorio;
import br.ufjf.dcc025.rufood.repositorio.ItemCardapioRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import br.ufjf.dcc025.rufood.repositorio.RestauranteRepositorio;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

public class PedidoClienteServico {
    private final Repositorio<Cliente> clienteRepositorio;
    private final Repositorio<Restaurante> restauranteRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<ItemCardapio> itemRepositorio;
    private final ClienteServico clienteServico;
    private final CupomServico cupomServico;
    private final FreteServico freteServico;
    private final PedidoRestauranteServico pedidoRestauranteServico;
    private final Random random;

    public PedidoClienteServico() throws DadoInvalidoException {
        this.clienteRepositorio = new ClienteRepositorio();
        this.restauranteRepositorio = new RestauranteRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
        this.itemRepositorio = new ItemCardapioRepositorio();
        this.clienteServico = new ClienteServico();
        this.cupomServico = new CupomServico();
        this.freteServico = new FreteServico();
        this.pedidoRestauranteServico = new PedidoRestauranteServico();
        this.random = new Random();
    }

    public Pedido montarPedido(String idCliente, String idRestaurante, List<ItemPedido> itens, String codigoCupom)
            throws DadoInvalidoException, RestauranteIndisponivelException, CupomInvalidoException,
            PersistenciaException {
        Cliente cliente = clienteServico.buscarCliente(idCliente);
        Restaurante restaurante = buscarRestauranteObrigatorio(idRestaurante);
        clienteServico.verificarRestauranteDisponivel(restaurante);
        if (itens == null || itens.isEmpty()) {
            throw new DadoInvalidoException("Adicione ao menos um item ao pedido.");
        }
        verificarItensDisponiveis(itens, restaurante.getId());
        Cupom cupom = null;
        if (codigoCupom != null && !codigoCupom.trim().isEmpty()) {
            cupom = cupomServico.validarCupom(codigoCupom, restaurante.getId(), LocalDate.now());
        }
        double frete = freteServico.calcularFrete(restaurante.getEndereco(), cliente.getEndereco());
        return new Pedido(null, cliente, restaurante, null, itens, cupom,
                SituacaoPedido.AGUARDANDO_ACEITE, gerarCodigoEntrega(), frete, 0);
    }

    public double calcularValorItens(Pedido pedido) {
        double valorItens = 0;
        for (ItemPedido itemPedido : pedido.getItens()) {
            valorItens += itemPedido.getItem().getPreco() * itemPedido.getQuantidade();
        }
        return valorItens;
    }

    public double calcularDesconto(Pedido pedido) {
        return cupomServico.calcularDesconto(pedido.getCupom(), calcularValorItens(pedido));
    }

    public double calcularTotal(Pedido pedido) {
        return pedidoRestauranteServico.calcularValorTotalPedido(pedido);
    }

    public Pedido confirmarPedido(Pedido pedido) throws DadoInvalidoException, RestauranteIndisponivelException,
            SaldoInsuficienteException, PersistenciaException {
        if (pedido == null) {
            throw new DadoInvalidoException("Monte o pedido antes de confirmar.");
        }
        Restaurante restaurante = buscarRestauranteObrigatorio(pedido.getRestaurante().getId());
        clienteServico.verificarRestauranteDisponivel(restaurante);
        verificarItensDisponiveis(pedido.getItens(), restaurante.getId());
        Cliente cliente = clienteServico.buscarCliente(pedido.getCliente().getId());
        double total = calcularTotal(pedido);
        debitar(cliente, total, "Saldo insuficiente para este pedido.");
        pedidoRepositorio.salvar(pedido);
        return pedido;
    }

    public Pedido darGorjeta(String idCliente, String idPedido, double valor) throws DadoInvalidoException,
            SituacaoInvalidaException, SaldoInsuficienteException, PersistenciaException {
        if (valor <= 0) {
            throw new DadoInvalidoException("O valor da gorjeta deve ser positivo.");
        }
        Cliente cliente = clienteServico.buscarCliente(idCliente);
        Pedido pedido = buscarPedidoObrigatorio(idPedido);
        if (!pedido.getCliente().getId().equals(cliente.getId())) {
            throw new DadoInvalidoException("Este pedido nao pertence a este cliente.");
        }
        if (pedido.getSituacao() != SituacaoPedido.ENTREGUE) {
            throw new SituacaoInvalidaException("A gorjeta so pode ser dada depois da entrega.");
        }
        if (pedido.getMotoboy() == null) {
            throw new SituacaoInvalidaException("Este pedido nao tem motoboy para receber a gorjeta.");
        }
        if (pedido.getGorjeta() > 0) {
            throw new SituacaoInvalidaException("A gorjeta deste pedido ja foi dada.");
        }
        debitar(cliente, valor, "Saldo insuficiente para esta gorjeta.");
        pedido.setGorjeta(valor);
        pedidoRepositorio.salvar(pedido);
        return pedido;
    }

    private void debitar(Cliente cliente, double valor, String mensagem)
            throws DadoInvalidoException, SaldoInsuficienteException, PersistenciaException {
        if (cliente.getSaldo() < valor) {
            throw new SaldoInsuficienteException(mensagem);
        }
        cliente.setSaldo(cliente.getSaldo() - valor);
        clienteRepositorio.salvar(cliente);
    }

    private String gerarCodigoEntrega() {
        return String.valueOf(1000 + random.nextInt(9000));
    }

    private Restaurante buscarRestauranteObrigatorio(String idRestaurante)
            throws DadoInvalidoException, PersistenciaException {
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do restaurante e obrigatorio.");
        }
        Restaurante restaurante = restauranteRepositorio.buscarPorId(idRestaurante.trim());
        if (restaurante == null) {
            throw new DadoInvalidoException("Restaurante nao encontrado.");
        }
        return restaurante;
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

    private void verificarItensDisponiveis(List<ItemPedido> itens, String idRestaurante)
            throws DadoInvalidoException, PersistenciaException {
        for (ItemPedido itemPedido : itens) {
            ItemCardapio atual = itemRepositorio.buscarPorId(itemPedido.getItem().getId());
            if (atual == null || !atual.isDisponivel() || !idRestaurante.equals(atual.getIdRestaurante())) {
                throw new DadoInvalidoException(
                        "O item " + itemPedido.getItem().getNome() + " nao esta disponivel para compra.");
            }
        }
    }
}

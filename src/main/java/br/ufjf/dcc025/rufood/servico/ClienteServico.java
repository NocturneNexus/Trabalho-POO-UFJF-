/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.RestauranteIndisponivelException;
import br.ufjf.dcc025.rufood.modelo.Avaliacao;
import br.ufjf.dcc025.rufood.modelo.Avaliavel;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.repositorio.AvaliacaoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.ClienteRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import br.ufjf.dcc025.rufood.repositorio.RestauranteRepositorio;
import java.util.ArrayList;
import java.util.List;

public class ClienteServico {
    private final Repositorio<Cliente> clienteRepositorio;
    private final Repositorio<Restaurante> restauranteRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Avaliacao> avaliacaoRepositorio;
    private final RestauranteServico restauranteServico;

    public ClienteServico() {
        this.clienteRepositorio = new ClienteRepositorio();
        this.restauranteRepositorio = new RestauranteRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
        this.avaliacaoRepositorio = new AvaliacaoRepositorio();
        this.restauranteServico = new RestauranteServico();
    }

    public Cliente buscarCliente(String idCliente) throws DadoInvalidoException, PersistenciaException {
        if (idCliente == null || idCliente.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do cliente e obrigatorio.");
        }
        Cliente cliente = clienteRepositorio.buscarPorId(idCliente.trim());
        if (cliente == null) {
            throw new DadoInvalidoException("Cliente nao encontrado.");
        }
        return cliente;
    }

    public double consultarSaldo(String idCliente) throws DadoInvalidoException, PersistenciaException {
        return buscarCliente(idCliente).getSaldo();
    }

    public Cliente adicionarCredito(String idCliente, double valor) throws DadoInvalidoException, PersistenciaException {
        if (valor <= 0) {
            throw new DadoInvalidoException("O valor da recarga deve ser positivo.");
        }
        Cliente cliente = buscarCliente(idCliente);
        cliente.setSaldo(cliente.getSaldo() + valor);
        clienteRepositorio.salvar(cliente);
        return cliente;
    }

    public List<Restaurante> buscarRestaurantes(String termo) throws PersistenciaException {
        String busca = "";
        if (termo != null) {
            busca = termo.trim().toLowerCase();
        }
        List<Avaliacao> avaliacoes = avaliacaoRepositorio.listarTodos();
        List<Restaurante> encontrados = new ArrayList<>();
        for (Restaurante restaurante : restauranteRepositorio.listarTodos()) {
            if (restaurante.getNome().toLowerCase().contains(busca)
                    || restaurante.getTipoComida().toLowerCase().contains(busca)) {
                carregarAvaliacoes(restaurante, restaurante.getId(), avaliacoes);
                encontrados.add(restaurante);
            }
        }
        return encontrados;
    }

    public String descreverFuncionamento(Restaurante restaurante) throws DadoInvalidoException, PersistenciaException {
        if (!restaurante.isAberto()) {
            return "Fechado";
        }
        if (atingiuLimiteDePedidos(restaurante)) {
            return "Limite de pedidos atingido";
        }
        return "Aberto";
    }

    public void verificarRestauranteDisponivel(Restaurante restaurante)
            throws RestauranteIndisponivelException, DadoInvalidoException, PersistenciaException {
        if (!restaurante.isAberto()) {
            throw new RestauranteIndisponivelException("O restaurante esta fechado e nao recebe pedidos.");
        }
        if (atingiuLimiteDePedidos(restaurante)) {
            throw new RestauranteIndisponivelException(
                    "O restaurante atingiu o limite de pedidos em andamento. Tente mais tarde.");
        }
    }

    public List<Pedido> listarPedidos(String idCliente) throws DadoInvalidoException, PersistenciaException {
        Cliente cliente = buscarCliente(idCliente);
        List<Avaliacao> avaliacoes = avaliacaoRepositorio.listarTodos();
        List<Pedido> aguardandoCliente = new ArrayList<>();
        List<Pedido> demais = new ArrayList<>();
        for (Pedido pedido : pedidoRepositorio.listarTodos()) {
            if (!pedido.getCliente().getId().equals(cliente.getId())) {
                continue;
            }
            carregarAvaliacoes(pedido.getRestaurante(), pedido.getRestaurante().getId(), avaliacoes);
            if (pedido.getMotoboy() != null) {
                carregarAvaliacoes(pedido.getMotoboy(), pedido.getMotoboy().getId(), avaliacoes);
            }
            if (possuiAcaoPendente(pedido)) {
                aguardandoCliente.add(pedido);
            } else {
                demais.add(pedido);
            }
        }
        List<Pedido> ordenados = new ArrayList<>(aguardandoCliente);
        ordenados.addAll(demais);
        return ordenados;
    }

    public boolean possuiAcaoPendente(Pedido pedido) throws PersistenciaException {
        if (pedido.getSituacao() == SituacaoPedido.EM_ENTREGA) {
            return true;
        }
        if (pedido.getSituacao() != SituacaoPedido.ENTREGUE) {
            return false;
        }
        if (!foiAvaliado(pedido.getRestaurante().getId(), pedido.getId())) {
            return true;
        }
        return pedido.getMotoboy() != null && !foiAvaliado(pedido.getMotoboy().getId(), pedido.getId());
    }

    private boolean atingiuLimiteDePedidos(Restaurante restaurante) throws DadoInvalidoException, PersistenciaException {
        int emAndamento = restauranteServico.contarPedidosEmAndamento(restaurante.getId());
        return emAndamento >= restaurante.getLimitePedidos();
    }

    private boolean foiAvaliado(String idAvaliado, String idPedido) throws PersistenciaException {
        return avaliacaoRepositorio.buscarPorId(AvaliacaoRepositorio.chave(idAvaliado, idPedido)) != null;
    }

    private void carregarAvaliacoes(Avaliavel avaliavel, String idAvaliado, List<Avaliacao> avaliacoes) {
        for (Avaliacao avaliacao : avaliacoes) {
            if (avaliacao.getIdAvaliado().equals(idAvaliado)) {
                avaliavel.adicionarAvaliacao(avaliacao);
            }
        }
    }
}

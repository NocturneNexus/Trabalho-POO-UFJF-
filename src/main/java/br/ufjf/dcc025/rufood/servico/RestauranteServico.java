/* Autor - Estêvão Incerti Almeida - 202565027AC */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Avaliacao;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import br.ufjf.dcc025.rufood.repositorio.RestauranteRepositorio;
import java.util.List;

public class RestauranteServico {
    private final Repositorio<Restaurante> restauranteRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;

    public RestauranteServico() {
        this.restauranteRepositorio = new RestauranteRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
    }

    public RestauranteServico(Repositorio<Restaurante> restauranteRepositorio, Repositorio<Pedido> pedidoRepositorio) throws DadoInvalidoException {
        if (restauranteRepositorio == null || pedidoRepositorio == null) {
            throw new DadoInvalidoException("Os repositorios sao obrigatorios.");
        }
        this.restauranteRepositorio = restauranteRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
    }

    public Restaurante cadastrarRestaurante(
            String nome,
            String email,
            String senha,
            Endereco endereco,
            String cnpj,
            String tipoComida,
            String horarioFuncionamento,
            boolean aberto,
            int limitePedidos
    ) throws DadoInvalidoException, PersistenciaException {
        Restaurante restaurante = new Restaurante(
                null,
                nome,
                email,
                senha,
                endereco,
                cnpj,
                tipoComida,
                horarioFuncionamento,
                aberto,
                limitePedidos
        );
        restauranteRepositorio.salvar(restaurante);
        return restaurante;
    }

    public void editarRestaurante(
            String idRestaurante,
            String nome,
            String email,
            String senha,
            Endereco endereco,
            String cnpj,
            String tipoComida,
            String horarioFuncionamento,
            boolean aberto,
            int limitePedidos
    ) throws DadoInvalidoException, PersistenciaException {
        Restaurante restaurante = buscarRestauranteObrigatorio(idRestaurante);
        restaurante.setNome(nome);
        restaurante.setEmail(email);
        restaurante.setSenha(senha);
        restaurante.setEndereco(endereco);
        restaurante.setCnpj(cnpj);
        restaurante.setTipoComida(tipoComida);
        restaurante.setHorarioFuncionamento(horarioFuncionamento);
        restaurante.setAberto(aberto);
        restaurante.setLimitePedidos(limitePedidos);
        restauranteRepositorio.salvar(restaurante);
    }

    public void removerRestaurante(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        buscarRestauranteObrigatorio(idRestaurante);
        restauranteRepositorio.remover(idRestaurante.trim());
    }

    public void configurarFuncionamento(
            String idRestaurante,
            String tipoComida,
            String horarioFuncionamento,
            boolean aberto,
            int limitePedidos
    ) throws DadoInvalidoException, PersistenciaException {
        Restaurante restaurante = buscarRestauranteObrigatorio(idRestaurante);
        restaurante.setTipoComida(tipoComida);
        restaurante.setHorarioFuncionamento(horarioFuncionamento);
        restaurante.setAberto(aberto);
        restaurante.setLimitePedidos(limitePedidos);
        restauranteRepositorio.salvar(restaurante);
    }

    public List<Restaurante> listarRestaurantes() throws PersistenciaException {
        return restauranteRepositorio.listarTodos();
    }

    public Restaurante buscarPorId(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        return buscarRestauranteObrigatorio(idRestaurante);
    }

    public int contarPedidosEmAndamento(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        buscarRestauranteObrigatorio(idRestaurante);
        List<Pedido> pedidos = pedidoRepositorio.listarTodos();
        int total = 0;
        for (Pedido pedido : pedidos) {
            if (pedido.getRestaurante() != null
                    && idRestaurante.trim().equals(pedido.getRestaurante().getId())
                    && pedido.getSituacao() != SituacaoPedido.ENTREGUE
                    && pedido.getSituacao() != SituacaoPedido.RECUSADO) {
                total++;
            }
        }
        return total;
    }

    public double calcularMediaAvaliacoes(String idRestaurante, List<Avaliacao> avaliacoes) throws DadoInvalidoException, PersistenciaException {
        Restaurante restaurante = buscarRestauranteObrigatorio(idRestaurante);
        restaurante.getAvaliacoes().clear();
        if (avaliacoes != null) {
            for (Avaliacao avaliacao : avaliacoes) {
                if (avaliacao != null && idRestaurante.trim().equals(avaliacao.getIdAvaliado())) {
                    restaurante.adicionarAvaliacao(avaliacao);
                }
            }
        }
        return restaurante.getMediaAvaliacoes();
    }

    private Restaurante buscarRestauranteObrigatorio(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do restaurante e obrigatorio.");
        }
        Restaurante restaurante = restauranteRepositorio.buscarPorId(idRestaurante.trim());
        if (restaurante == null) {
            throw new DadoInvalidoException("Restaurante nao encontrado.");
        }
        return restaurante;
    }
}
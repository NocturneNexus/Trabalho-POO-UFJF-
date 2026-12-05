/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Avaliacao;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.repositorio.ClienteRepositorio;
import br.ufjf.dcc025.rufood.repositorio.MotoboyRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import br.ufjf.dcc025.rufood.repositorio.RestauranteRepositorio;
import java.util.List;

public class RestauranteServico {
    private final Repositorio<Restaurante> restauranteRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Cliente> clienteRepositorio;
    private final Repositorio<Motoboy> motoboyRepositorio;

    public RestauranteServico() {
        this.restauranteRepositorio = new RestauranteRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
        this.clienteRepositorio = new ClienteRepositorio();
        this.motoboyRepositorio = new MotoboyRepositorio();
    }

    public RestauranteServico(Repositorio<Restaurante> restauranteRepositorio, Repositorio<Pedido> pedidoRepositorio) throws DadoInvalidoException {
        if (restauranteRepositorio == null || pedidoRepositorio == null) {
            throw new DadoInvalidoException("Os repositorios sao obrigatorios.");
        }
        this.restauranteRepositorio = restauranteRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
        this.clienteRepositorio = new ClienteRepositorio();
        this.motoboyRepositorio = new MotoboyRepositorio();
    }

    public RestauranteServico(
            Repositorio<Restaurante> restauranteRepositorio,
            Repositorio<Pedido> pedidoRepositorio,
            Repositorio<Cliente> clienteRepositorio
    ) throws DadoInvalidoException {
        if (restauranteRepositorio == null || pedidoRepositorio == null || clienteRepositorio == null) {
            throw new DadoInvalidoException("Os repositorios sao obrigatorios.");
        }
        this.restauranteRepositorio = restauranteRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.motoboyRepositorio = new MotoboyRepositorio();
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
        verificarEmailDisponivel(email, restaurante.getId());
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

    public void removerRestaurante(String idRestaurante)
            throws DadoInvalidoException, PersistenciaException, SituacaoInvalidaException {
        buscarRestauranteObrigatorio(idRestaurante);
        if (contarPedidosEmAndamento(idRestaurante) > 0) {
            throw new SituacaoInvalidaException("Nao e possivel remover um restaurante com pedido em andamento.");
        }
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

    private void verificarEmailDisponivel(String email, String idRestauranteAtual) throws DadoInvalidoException, PersistenciaException {
        if (email == null || email.trim().isEmpty()) {
            throw new DadoInvalidoException("O e-mail e obrigatorio.");
        }
        String emailNormalizado = email.trim();
        for (Restaurante outroRestaurante : restauranteRepositorio.listarTodos()) {
            if (outroRestaurante.getEmail() != null
                    && outroRestaurante.getEmail().equalsIgnoreCase(emailNormalizado)
                    && !outroRestaurante.getId().equals(idRestauranteAtual)) {
                throw new DadoInvalidoException("Este e-mail ja esta cadastrado.");
            }
        }
        for (Cliente cliente : clienteRepositorio.listarTodos()) {
            if (cliente.getEmail() != null && cliente.getEmail().equalsIgnoreCase(emailNormalizado)) {
                throw new DadoInvalidoException("Este e-mail ja esta cadastrado.");
            }
        }
        for (Motoboy motoboy : motoboyRepositorio.listarTodos()) {
            if (motoboy.getEmail() != null && motoboy.getEmail().equalsIgnoreCase(emailNormalizado)) {
                throw new DadoInvalidoException("Este e-mail ja esta cadastrado.");
            }
        }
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
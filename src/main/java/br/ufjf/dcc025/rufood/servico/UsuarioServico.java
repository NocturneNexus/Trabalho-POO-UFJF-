/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.modelo.Usuario;
import br.ufjf.dcc025.rufood.repositorio.ClienteRepositorio;
import br.ufjf.dcc025.rufood.repositorio.MotoboyRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import br.ufjf.dcc025.rufood.repositorio.RestauranteRepositorio;
import java.util.ArrayList;
import java.util.List;

public class UsuarioServico {
    private final Repositorio<Cliente> clienteRepositorio;
    private final Repositorio<Restaurante> restauranteRepositorio;
    private final Repositorio<Motoboy> motoboyRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final RestauranteServico restauranteServico;
    private final MotoboyServico motoboyServico;

    public UsuarioServico() {
        this.clienteRepositorio = new ClienteRepositorio();
        this.restauranteRepositorio = new RestauranteRepositorio();
        this.motoboyRepositorio = new MotoboyRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
        this.restauranteServico = new RestauranteServico();
        this.motoboyServico = new MotoboyServico();
    }

    public Usuario autenticar(String email, String senha) throws DadoInvalidoException, PersistenciaException {
        if (email == null || email.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new DadoInvalidoException("Informe o e-mail e a senha.");
        }
        for (Usuario usuario : listarUsuarios()) {
            if (usuario.getEmail().equalsIgnoreCase(email.trim()) && usuario.getSenha().equals(senha)) {
                return usuario;
            }
        }
        throw new DadoInvalidoException("E-mail ou senha incorretos.");
    }

    public Cliente cadastrarCliente(
            String nome,
            String email,
            String senha,
            Endereco endereco,
            String cpf
    ) throws DadoInvalidoException, PersistenciaException {
        verificarEmailDisponivel(email, null);
        Cliente cliente = new Cliente(null, nome, email, senha, endereco, cpf, 0);
        clienteRepositorio.salvar(cliente);
        return cliente;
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
        verificarEmailDisponivel(email, null);
        return restauranteServico.cadastrarRestaurante(
                nome, email, senha, endereco, cnpj, tipoComida, horarioFuncionamento, aberto, limitePedidos);
    }

    public Motoboy cadastrarMotoboy(
            String nome,
            String email,
            String senha,
            Endereco endereco,
            String cpf,
            boolean disponivel,
            double freteMinimo,
            int volumeMaximo
    ) throws DadoInvalidoException, PersistenciaException {
        verificarEmailDisponivel(email, null);
        return motoboyServico.cadastrarMotoboy(
                nome, email, senha, endereco, cpf, disponivel, freteMinimo, volumeMaximo);
    }

    public Cliente editarCliente(
            String idCliente,
            String nome,
            String email,
            String senha,
            Endereco endereco,
            String cpf
    ) throws DadoInvalidoException, PersistenciaException {
        Cliente cliente = buscarClienteObrigatorio(idCliente);
        verificarEmailDisponivel(email, cliente.getId());
        cliente.setNome(nome);
        cliente.setEmail(email);
        cliente.setSenha(senha);
        cliente.setEndereco(endereco);
        cliente.setCpf(cpf);
        clienteRepositorio.salvar(cliente);
        return cliente;
    }

    public void removerCliente(String idCliente)
            throws DadoInvalidoException, PersistenciaException, SituacaoInvalidaException {
        Cliente cliente = buscarClienteObrigatorio(idCliente);
        for (Pedido pedido : pedidoRepositorio.listarTodos()) {
            if (pedido.getCliente() != null
                    && cliente.getId().equals(pedido.getCliente().getId())
                    && pedido.getSituacao() != SituacaoPedido.ENTREGUE
                    && pedido.getSituacao() != SituacaoPedido.RECUSADO) {
                throw new SituacaoInvalidaException("Nao e possivel remover um cliente com pedido em andamento.");
            }
        }
        clienteRepositorio.remover(cliente.getId());
    }

    private void verificarEmailDisponivel(String email, String idDoDono) throws DadoInvalidoException, PersistenciaException {
        if (email == null || email.trim().isEmpty()) {
            throw new DadoInvalidoException("O e-mail e obrigatorio.");
        }
        for (Usuario usuario : listarUsuarios()) {
            if (usuario.getEmail().equalsIgnoreCase(email.trim()) && !usuario.getId().equals(idDoDono)) {
                throw new DadoInvalidoException("Este e-mail ja esta cadastrado.");
            }
        }
    }

    private List<Usuario> listarUsuarios() throws PersistenciaException {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.addAll(clienteRepositorio.listarTodos());
        usuarios.addAll(restauranteRepositorio.listarTodos());
        usuarios.addAll(motoboyRepositorio.listarTodos());
        return usuarios;
    }

    private Cliente buscarClienteObrigatorio(String idCliente) throws DadoInvalidoException, PersistenciaException {
        if (idCliente == null || idCliente.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do cliente e obrigatorio.");
        }
        Cliente cliente = clienteRepositorio.buscarPorId(idCliente.trim());
        if (cliente == null) {
            throw new DadoInvalidoException("Cliente nao encontrado.");
        }
        return cliente;
    }
}

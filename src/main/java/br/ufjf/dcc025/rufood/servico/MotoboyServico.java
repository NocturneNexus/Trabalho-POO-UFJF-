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
import br.ufjf.dcc025.rufood.repositorio.ClienteRepositorio;
import br.ufjf.dcc025.rufood.repositorio.MotoboyRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import br.ufjf.dcc025.rufood.repositorio.RestauranteRepositorio;
import java.util.List;

public class MotoboyServico {
    private final Repositorio<Motoboy> motoboyRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;
    private final Repositorio<Cliente> clienteRepositorio;
    private final Repositorio<Restaurante> restauranteRepositorio;

    public MotoboyServico() {
        this.motoboyRepositorio = new MotoboyRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
        this.clienteRepositorio = new ClienteRepositorio();
        this.restauranteRepositorio = new RestauranteRepositorio();
    }

    public MotoboyServico(Repositorio<Motoboy> motoboyRepositorio, Repositorio<Pedido> pedidoRepositorio) throws DadoInvalidoException {
        if (motoboyRepositorio == null || pedidoRepositorio == null) {
            throw new DadoInvalidoException("Os repositorios sao obrigatorios.");
        }
        this.motoboyRepositorio = motoboyRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
        this.clienteRepositorio = new ClienteRepositorio();
        this.restauranteRepositorio = new RestauranteRepositorio();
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
        Motoboy motoboy = new Motoboy(
                null,
                nome,
                email,
                senha,
                endereco,
                cpf,
                disponivel,
                freteMinimo,
                volumeMaximo
        );
        motoboyRepositorio.salvar(motoboy);
        return motoboy;
    }

    public void editarMotoboy(
            String idMotoboy,
            String nome,
            String email,
            String senha,
            Endereco endereco,
            String cpf,
            boolean disponivel,
            double freteMinimo,
            int volumeMaximo
    ) throws DadoInvalidoException, PersistenciaException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);
        verificarEmailDisponivel(email, motoboy.getId());
        motoboy.setNome(nome);
        motoboy.setEmail(email);
        motoboy.setSenha(senha);
        motoboy.setEndereco(endereco);
        motoboy.setCpf(cpf);
        motoboy.setDisponivel(disponivel);
        motoboy.setFreteMinimo(freteMinimo);
        motoboy.setVolumeMaximo(volumeMaximo);
        motoboyRepositorio.salvar(motoboy);
    }

    public void removerMotoboy(String idMotoboy)
            throws DadoInvalidoException, PersistenciaException, SituacaoInvalidaException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);
        for (Pedido pedido : pedidoRepositorio.listarTodos()) {
            if (pedido.getMotoboy() != null
                    && motoboy.getId().equals(pedido.getMotoboy().getId())
                    && pedido.getSituacao() != SituacaoPedido.ENTREGUE
                    && pedido.getSituacao() != SituacaoPedido.RECUSADO) {
                throw new SituacaoInvalidaException("Nao e possivel remover um motoboy com pedido em andamento.");
            }
        }
        motoboyRepositorio.remover(motoboy.getId());
    }

    public void configurarPreferencias(
            String idMotoboy,
            boolean disponivel,
            double freteMinimo,
            int volumeMaximo
    ) throws DadoInvalidoException, PersistenciaException {
        Motoboy motoboy = buscarMotoboyObrigatorio(idMotoboy);
        motoboy.setDisponivel(disponivel);
        motoboy.setFreteMinimo(freteMinimo);
        motoboy.setVolumeMaximo(volumeMaximo);
        motoboyRepositorio.salvar(motoboy);
    }

    public Motoboy buscarPorId(String idMotoboy) throws DadoInvalidoException, PersistenciaException {
        return buscarMotoboyObrigatorio(idMotoboy);
    }

    public List<Motoboy> listarMotoboys() throws PersistenciaException {
        return motoboyRepositorio.listarTodos();
    }

    private void verificarEmailDisponivel(String email, String idMotoboyAtual) throws DadoInvalidoException, PersistenciaException {
        if (email == null || email.trim().isEmpty()) {
            throw new DadoInvalidoException("O e-mail e obrigatorio.");
        }
        String emailNormalizado = email.trim();
        for (Motoboy outroMotoboy : motoboyRepositorio.listarTodos()) {
            if (outroMotoboy.getEmail() != null
                    && outroMotoboy.getEmail().equalsIgnoreCase(emailNormalizado)
                    && !outroMotoboy.getId().equals(idMotoboyAtual)) {
                throw new DadoInvalidoException("Este e-mail ja esta cadastrado.");
            }
        }
        for (Cliente cliente : clienteRepositorio.listarTodos()) {
            if (cliente.getEmail() != null && cliente.getEmail().equalsIgnoreCase(emailNormalizado)) {
                throw new DadoInvalidoException("Este e-mail ja esta cadastrado.");
            }
        }
        for (Restaurante restaurante : restauranteRepositorio.listarTodos()) {
            if (restaurante.getEmail() != null && restaurante.getEmail().equalsIgnoreCase(emailNormalizado)) {
                throw new DadoInvalidoException("Este e-mail ja esta cadastrado.");
            }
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
}
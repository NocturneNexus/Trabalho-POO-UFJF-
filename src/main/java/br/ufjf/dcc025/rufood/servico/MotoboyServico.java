/* Autor - Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.repositorio.MotoboyRepositorio;
import br.ufjf.dcc025.rufood.repositorio.PedidoRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import java.util.List;

/**
 * Regras de cadastro, edição, remoção e preferências dos motoboys.
 */
public class MotoboyServico {
    private final Repositorio<Motoboy> motoboyRepositorio;
    private final Repositorio<Pedido> pedidoRepositorio;

    public MotoboyServico() {
        this.motoboyRepositorio = new MotoboyRepositorio();
        this.pedidoRepositorio = new PedidoRepositorio();
    }

    // Permite informar outros repositórios (útil em testes)
    public MotoboyServico(Repositorio<Motoboy> motoboyRepositorio, Repositorio<Pedido> pedidoRepositorio) throws DadoInvalidoException {
        if (motoboyRepositorio == null || pedidoRepositorio == null) {
            throw new DadoInvalidoException("Os repositorios sao obrigatorios.");
        }
        this.motoboyRepositorio = motoboyRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
    }

    // O id nulo faz o próprio modelo gerar um UUID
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

    // Só grava se todos os setters aceitarem os novos dados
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

    // Não permite remover quem tem pedido assumido e ainda não concluído,
    // pois esse pedido ficaria preso a um motoboy inexistente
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

    // Centraliza a validação do id e a mensagem de "não encontrado"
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
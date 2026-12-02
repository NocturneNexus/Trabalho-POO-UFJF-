/* Autor - Estêvão Incerti Almeida - 202565027AC */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Restaurante extends Usuario implements Avaliavel {
    private String cnpj;
    private String tipoComida;
    private String horarioFuncionamento;
    private boolean aberto;
    private int limitePedidos;
    private List<ItemCardapio> cardapio;
    private List<Cupom> cupons;
    private List<Avaliacao> avaliacoes;

    public Restaurante(String id, String nome, String email, String senha, Endereco endereco, String cnpj, String tipoComida, String horarioFuncionamento, boolean aberto, int limitePedidos) throws DadoInvalidoException {
        super(id, nome, email, senha, endereco);
        setCnpj(cnpj);
        setTipoComida(tipoComida);
        setHorarioFuncionamento(horarioFuncionamento);
        this.aberto = aberto;
        setLimitePedidos(limitePedidos);
        this.cardapio = new ArrayList<>();
        this.cupons = new ArrayList<>();
        this.avaliacoes = new ArrayList<>();
    }

    @Override
    public String getPerfil() {
        return "RESTAURANTE";
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) throws DadoInvalidoException {
        if (cnpj == null || cnpj.trim().isEmpty()) {
            throw new DadoInvalidoException("O CNPJ e obrigatorio.");
        }
        this.cnpj = cnpj.trim();
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public void setTipoComida(String tipoComida) throws DadoInvalidoException {
        if (tipoComida == null || tipoComida.trim().isEmpty()) {
            throw new DadoInvalidoException("O tipo de comida e obrigatorio.");
        }
        this.tipoComida = tipoComida.trim();
    }

    public String getHorarioFuncionamento() {
        return horarioFuncionamento;
    }

    public void setHorarioFuncionamento(String horarioFuncionamento) throws DadoInvalidoException {
        if (horarioFuncionamento == null || horarioFuncionamento.trim().isEmpty()) {
            throw new DadoInvalidoException("O horario de funcionamento e obrigatorio.");
        }
        this.horarioFuncionamento = horarioFuncionamento.trim();
    }

    public boolean isAberto() {
        return aberto;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    public int getLimitePedidos() {
        return limitePedidos;
    }

    public void setLimitePedidos(int limitePedidos) throws DadoInvalidoException {
        if (limitePedidos <= 0) {
            throw new DadoInvalidoException("O limite de pedidos deve ser maior que zero.");
        }
        this.limitePedidos = limitePedidos;
    }

    public List<ItemCardapio> getCardapio() {
        return cardapio;
    }

    public List<Cupom> getCupons() {
        return cupons;
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    @Override
    public void adicionarAvaliacao(Avaliacao avaliacao) {
        if (avaliacao != null) {
            this.avaliacoes.add(avaliacao);
        }
    }

    @Override
    public double getMediaAvaliacoes() {
        if (avaliacoes == null || avaliacoes.isEmpty()) {
            return 0.0;
        }
        int soma = 0;
        for (Avaliacao avaliacao : avaliacoes) {
            soma += avaliacao.getEstrelas();
        }
        return (double) soma / avaliacoes.size();
    }

    @Override
    public String toString() {
        return nome + " (" + String.format("%.1f", getMediaAvaliacoes()) + " estrelas)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Restaurante outro)) {
            return false;
        }
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
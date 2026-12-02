/* Autor - Estêvão Incerti Almeida - 202565027AC */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Motoboy extends Usuario implements Avaliavel {
    private String cpf;
    private boolean disponivel;
    private double freteMinimo;
    private int volumeMaximo;
    private List<Avaliacao> avaliacoes;

    public Motoboy(String id, String nome, String email, String senha, Endereco endereco, String cpf, boolean disponivel, double freteMinimo, int volumeMaximo) throws DadoInvalidoException {
        super(id, nome, email, senha, endereco);
        setCpf(cpf);
        this.disponivel = disponivel;
        setFreteMinimo(freteMinimo);
        setVolumeMaximo(volumeMaximo);
        this.avaliacoes = new ArrayList<>();
    }

    @Override
    public String getPerfil() {
        return "MOTOBOY";
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws DadoInvalidoException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new DadoInvalidoException("O CPF e obrigatorio.");
        }
        this.cpf = cpf.trim();
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public double getFreteMinimo() {
        return freteMinimo;
    }

    public void setFreteMinimo(double freteMinimo) throws DadoInvalidoException {
        if (freteMinimo < 0) {
            throw new DadoInvalidoException("O frete minimo nao pode ser negativo.");
        }
        this.freteMinimo = freteMinimo;
    }

    public int getVolumeMaximo() {
        return volumeMaximo;
    }

    public void setVolumeMaximo(int volumeMaximo) throws DadoInvalidoException {
        if (volumeMaximo <= 0) {
            throw new DadoInvalidoException("O volume maximo deve ser maior que zero.");
        }
        this.volumeMaximo = volumeMaximo;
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
        if (!(o instanceof Motoboy outro)) {
            return false;
        }
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
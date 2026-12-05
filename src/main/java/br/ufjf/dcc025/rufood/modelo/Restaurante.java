/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Restaurante extends Usuario implements Avaliavel {
    private static final int[] PESOS_CNPJ_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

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
        if (!cnpjValido(cnpj)) {
            throw new DadoInvalidoException("O CNPJ informado e invalido.");
        }
        this.cnpj = cnpj.replaceAll("\\D", "");
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public void setTipoComida(String tipoComida) throws DadoInvalidoException {
        if (tipoComida == null || tipoComida.trim().isEmpty()) {
            throw new DadoInvalidoException("O tipo de comida e obrigatorio.");
        }
        validarTextoSemSeparadores(tipoComida);
        this.tipoComida = tipoComida.trim();
    }

    public String getHorarioFuncionamento() {
        return horarioFuncionamento;
    }

    public void setHorarioFuncionamento(String horarioFuncionamento) throws DadoInvalidoException {
        if (horarioFuncionamento == null || horarioFuncionamento.trim().isEmpty()) {
            throw new DadoInvalidoException("O horario de funcionamento e obrigatorio.");
        }
        validarTextoSemSeparadores(horarioFuncionamento);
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

    private void validarTextoSemSeparadores(String valor) throws DadoInvalidoException {
        if (valor != null && (valor.contains(";") || valor.contains(",") || valor.contains("|"))) {
            throw new DadoInvalidoException("O texto nao pode conter ; , ou |.");
        }
    }

    private boolean cnpjValido(String valor) {
        if (valor == null) {
            return false;
        }
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.length() != 14 || digitos.chars().distinct().count() == 1) {
            return false;
        }
        int soma1 = 0;
        for (int i = 0; i < 12; i++) {
            soma1 += (digitos.charAt(i) - '0') * PESOS_CNPJ_1[i];
        }
        int resto1 = soma1 % 11;
        int dv1 = (resto1 < 2) ? 0 : 11 - resto1;
        if ((digitos.charAt(12) - '0') != dv1) {
            return false;
        }
        int soma2 = 0;
        for (int i = 0; i < 13; i++) {
            soma2 += (digitos.charAt(i) - '0') * PESOS_CNPJ_2[i];
        }
        int resto2 = soma2 % 11;
        int dv2 = (resto2 < 2) ? 0 : 11 - resto2;
        return (digitos.charAt(13) - '0') == dv2;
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
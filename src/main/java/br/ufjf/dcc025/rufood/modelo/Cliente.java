/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.util.Objects;

public class Cliente extends Usuario {
    private String cpf;
    private double saldo;

    public Cliente(String id, String nome, String email, String senha, Endereco endereco, String cpf, double saldo) throws DadoInvalidoException {
        super(id, nome, email, senha, endereco);
        setCpf(cpf);
        setSaldo(saldo);
    }

    @Override
    public String getPerfil() {
        return "CLIENTE";
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws DadoInvalidoException {
        if (!cpfValido(cpf)) {
            throw new DadoInvalidoException("O CPF informado e invalido.");
        }
        this.cpf = cpf.replaceAll("\\D", "");
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) throws DadoInvalidoException {
        if (saldo < 0) {
            throw new DadoInvalidoException("O saldo nao pode ser negativo.");
        }
        this.saldo = saldo;
    }

    private boolean cpfValido(String valor) {
        if (valor == null) {
            return false;
        }
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.length() != 11 || digitos.chars().distinct().count() == 1) {
            return false;
        }
        int soma1 = 0;
        for (int i = 0; i < 9; i++) {
            soma1 += (digitos.charAt(i) - '0') * (10 - i);
        }
        int resto1 = soma1 % 11;
        int dv1 = (resto1 < 2) ? 0 : 11 - resto1;
        if ((digitos.charAt(9) - '0') != dv1) {
            return false;
        }
        int soma2 = 0;
        for (int i = 0; i < 10; i++) {
            soma2 += (digitos.charAt(i) - '0') * (11 - i);
        }
        int resto2 = soma2 % 11;
        int dv2 = (resto2 < 2) ? 0 : 11 - resto2;
        return (digitos.charAt(10) - '0') == dv2;
    }

    @Override
    public String toString() {
        return nome + " - Saldo: R$ " + String.format("%.2f", saldo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cliente outro)) {
            return false;
        }
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
/* Autor - Estêvão Incerti Almeida - 202565027AC */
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
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new DadoInvalidoException("O CPF e obrigatorio.");
        }
        this.cpf = cpf.trim();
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
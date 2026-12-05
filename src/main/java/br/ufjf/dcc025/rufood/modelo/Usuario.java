/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.util.UUID;

public abstract class Usuario {
    protected String id;
    protected String nome;
    protected String email;
    protected String senha;
    protected Endereco endereco;

    protected Usuario(String id, String nome, String email, String senha, Endereco endereco) throws DadoInvalidoException {
        if (id == null || id.trim().isEmpty()) {
            this.id = UUID.randomUUID().toString();
        } else {
            this.id = id.trim();
        }
        setNome(nome);
        setEmail(email);
        setSenha(senha);
        setEndereco(endereco);
    }

    public abstract String getPerfil();

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws DadoInvalidoException {
        if (nome == null || nome.trim().length() <= 1) {
            throw new DadoInvalidoException("O nome deve ter mais de um caractere.");
        }
        validarSemPontoEVirgula(nome, "O nome");
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws DadoInvalidoException {
        if (email == null || email.trim().isEmpty()) {
            throw new DadoInvalidoException("O e-mail e obrigatorio.");
        }
        validarSemPontoEVirgula(email, "O e-mail");
        this.email = email.trim();
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) throws DadoInvalidoException {
        if (senha == null || senha.trim().isEmpty()) {
            throw new DadoInvalidoException("A senha e obrigatoria.");
        }
        validarSemPontoEVirgula(senha, "A senha");
        this.senha = senha;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) throws DadoInvalidoException {
        if (endereco == null) {
            throw new DadoInvalidoException("O endereco e obrigatorio.");
        }
        this.endereco = endereco;
    }

    private void validarSemPontoEVirgula(String valor, String campo) throws DadoInvalidoException {
        if (valor.contains(";")) {
            throw new DadoInvalidoException(campo + " nao pode conter ;.");
        }
    }

    @Override
    public String toString() {
        return nome + " (" + getPerfil() + ")";
    }
}
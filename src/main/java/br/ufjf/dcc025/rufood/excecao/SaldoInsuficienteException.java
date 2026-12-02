/* Autor - Estêvão Incerti Almeida - 202565027AC */
package main.java.br.ufjf.dcc025.rufood.excecao;

public class SaldoInsuficienteException extends RUFoodException {
    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
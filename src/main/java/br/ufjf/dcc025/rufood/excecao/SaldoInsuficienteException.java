/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.excecao;

public class SaldoInsuficienteException extends RUFoodException {
    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
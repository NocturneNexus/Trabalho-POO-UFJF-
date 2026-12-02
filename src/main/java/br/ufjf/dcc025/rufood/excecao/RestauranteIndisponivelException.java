/* Autor - Estêvão Incerti Almeida - 202565027AC */
package br.ufjf.dcc025.rufood.excecao;

public class RestauranteIndisponivelException extends RUFoodException {
    public RestauranteIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.enums.TipoDesconto;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.time.LocalDate;

public class Cupom {
    private String codigo;
    private TipoDesconto tipo;
    private double valor;
    private LocalDate validade;
    private String idRestaurante;

    public Cupom(String codigo, TipoDesconto tipo, double valor, LocalDate validade, String idRestaurante) throws DadoInvalidoException {
        if (codigo != null && (codigo.contains(";") || codigo.contains(",") || codigo.contains("|"))) {
            throw new DadoInvalidoException("O texto nao pode conter ; , ou |.");
        }
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DadoInvalidoException("O codigo do cupom e obrigatorio.");
        }
        if (tipo == null) {
            throw new DadoInvalidoException("O tipo de desconto e obrigatorio.");
        }
        if (valor <= 0) {
            throw new DadoInvalidoException("O valor do desconto deve ser positivo.");
        }
        if (tipo == TipoDesconto.PERCENTUAL && valor > 100) {
            throw new DadoInvalidoException("O percentual de desconto nao pode ser maior que 100.");
        }
        if (validade == null) {
            throw new DadoInvalidoException("A validade do cupom e obrigatoria.");
        }
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O restaurante do cupom e obrigatorio.");
        }
        this.codigo = codigo.trim();
        this.tipo = tipo;
        this.valor = valor;
        this.validade = validade;
        this.idRestaurante = idRestaurante.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoDesconto getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public String getIdRestaurante() {
        return idRestaurante;
    }

    @Override
    public String toString() {
        return codigo + " (" + tipo + " " + valor + ")";
    }
}
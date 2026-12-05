/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.enums.TipoDesconto;
import br.ufjf.dcc025.rufood.excecao.CupomInvalidoException;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Cupom;
import br.ufjf.dcc025.rufood.repositorio.CupomRepositorio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CupomServico {
    private final CupomRepositorio cupomRepositorio;

    public CupomServico() {
        this.cupomRepositorio = new CupomRepositorio();
    }

    public CupomServico(CupomRepositorio cupomRepositorio) throws DadoInvalidoException {
        if (cupomRepositorio == null) {
            throw new DadoInvalidoException("O repositorio de cupons e obrigatorio.");
        }
        this.cupomRepositorio = cupomRepositorio;
    }

    public Cupom criarCupom(
            String codigo,
            TipoDesconto tipo,
            double valor,
            LocalDate validade,
            String idRestaurante
    ) throws DadoInvalidoException, PersistenciaException {
        Cupom existente = cupomRepositorio.buscarPorCodigoERestaurante(codigo, idRestaurante);
        if (existente != null) {
            throw new DadoInvalidoException("Ja existe um cupom com este codigo.");
        }
        Cupom cupom = new Cupom(codigo, tipo, valor, validade, idRestaurante);
        cupomRepositorio.salvar(cupom);
        return cupom;
    }

    public List<Cupom> listarCuponsPorRestaurante(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do restaurante e obrigatorio.");
        }
        List<Cupom> todos = cupomRepositorio.listarTodos();
        List<Cupom> doRestaurante = new ArrayList<>();
        for (Cupom cupom : todos) {
            if (idRestaurante.trim().equals(cupom.getIdRestaurante())) {
                doRestaurante.add(cupom);
            }
        }
        return doRestaurante;
    }

    public Cupom validarCupom(String codigo, String idRestaurante, LocalDate dataReferencia) throws CupomInvalidoException, PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new CupomInvalidoException("Informe o codigo do cupom.");
        }
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new CupomInvalidoException("Restaurante do cupom nao informado.");
        }
        LocalDate referencia = (dataReferencia != null) ? dataReferencia : LocalDate.now();
        Cupom cupom = cupomRepositorio.buscarPorCodigoERestaurante(codigo.trim(), idRestaurante.trim());
        if (cupom == null) {
            throw new CupomInvalidoException("Cupom inexistente para este restaurante.");
        }
        if (cupom.getValidade().isBefore(referencia)) {
            throw new CupomInvalidoException("Cupom vencido.");
        }
        return cupom;
    }

    public double calcularDesconto(Cupom cupom, double subtotalItens) {
        if (cupom == null || subtotalItens <= 0) {
            return 0.0;
        }
        double desconto;
        if (cupom.getTipo() == TipoDesconto.FIXO) {
            desconto = cupom.getValor();
        } else {
            desconto = subtotalItens * (cupom.getValor() / 100.0);
        }
        if (desconto > subtotalItens) {
            return subtotalItens;
        }
        return desconto;
    }
}
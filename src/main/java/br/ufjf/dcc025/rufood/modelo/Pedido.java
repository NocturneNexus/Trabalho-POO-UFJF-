/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.modelo;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Pedido {
    private String id;
    private Cliente cliente;
    private Restaurante restaurante;
    private Motoboy motoboy;
    private List<ItemPedido> itens;
    private Cupom cupom;
    private SituacaoPedido situacao;
    private String codigoEntrega;
    private double frete;
    private double gorjeta;

    public Pedido(String id, Cliente cliente, Restaurante restaurante, Motoboy motoboy, List<ItemPedido> itens, Cupom cupom, SituacaoPedido situacao, String codigoEntrega, double frete, double gorjeta) throws DadoInvalidoException {
        if (id == null || id.trim().isEmpty()) {
            this.id = UUID.randomUUID().toString();
        } else {
            this.id = id.trim();
        }
        if (cliente == null) {
            throw new DadoInvalidoException("O cliente do pedido e obrigatorio.");
        }
        if (restaurante == null) {
            throw new DadoInvalidoException("O restaurante do pedido e obrigatorio.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new DadoInvalidoException("O pedido deve conter ao menos um item.");
        }
        if (situacao == null) {
            throw new DadoInvalidoException("A situacao do pedido e obrigatoria.");
        }
        if (codigoEntrega == null || codigoEntrega.trim().isEmpty()) {
            throw new DadoInvalidoException("O codigo de entrega e obrigatorio.");
        }
        if (frete < 0) {
            throw new DadoInvalidoException("O frete nao pode ser negativo.");
        }
        if (gorjeta < 0) {
            throw new DadoInvalidoException("A gorjeta nao pode ser negativa.");
        }
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.motoboy = motoboy;
        this.itens = new ArrayList<>(itens);
        this.cupom = cupom;
        this.situacao = situacao;
        this.codigoEntrega = codigoEntrega.trim();
        this.frete = frete;
        this.gorjeta = gorjeta;
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public Motoboy getMotoboy() {
        return motoboy;
    }

    public void setMotoboy(Motoboy motoboy) {
        this.motoboy = motoboy;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public Cupom getCupom() {
        return cupom;
    }

    public SituacaoPedido getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoPedido situacao) throws DadoInvalidoException {
        if (situacao == null) {
            throw new DadoInvalidoException("A situacao do pedido e obrigatoria.");
        }
        this.situacao = situacao;
    }

    public String getCodigoEntrega() {
        return codigoEntrega;
    }

    public double getFrete() {
        return frete;
    }

    public double getGorjeta() {
        return gorjeta;
    }

    public void setGorjeta(double gorjeta) throws DadoInvalidoException {
        if (gorjeta < 0) {
            throw new DadoInvalidoException("A gorjeta nao pode ser negativa.");
        }
        this.gorjeta = gorjeta;
    }

    @Override
    public String toString() {
        return "Pedido " + id + " - " + situacao;
    }
}
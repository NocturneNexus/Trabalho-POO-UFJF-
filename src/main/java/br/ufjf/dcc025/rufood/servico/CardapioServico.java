/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.servico;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.ItemCardapio;
import br.ufjf.dcc025.rufood.repositorio.ItemCardapioRepositorio;
import br.ufjf.dcc025.rufood.repositorio.Repositorio;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CardapioServico {
    private final Repositorio<ItemCardapio> itemRepositorio;

    public CardapioServico() {
        this.itemRepositorio = new ItemCardapioRepositorio();
    }

    public CardapioServico(Repositorio<ItemCardapio> itemRepositorio) throws DadoInvalidoException {
        if (itemRepositorio == null) {
            throw new DadoInvalidoException("O repositorio de itens e obrigatorio.");
        }
        this.itemRepositorio = itemRepositorio;
    }

    public ItemCardapio cadastrarItem(
            String idRestaurante,
            String nome,
            String descricao,
            double preco,
            String secao,
            boolean disponivel,
            boolean pratoDoDia
    ) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = new ItemCardapio(null, idRestaurante, nome, descricao, preco, secao, disponivel, pratoDoDia);
        itemRepositorio.salvar(item);
        return item;
    }

    public void editarItem(
            String idRestaurante,
            String idItem,
            String nome,
            String descricao,
            double preco,
            String secao,
            boolean disponivel,
            boolean pratoDoDia
    ) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = buscarItemDoRestaurante(idRestaurante, idItem);
        item.setNome(nome);
        item.setDescricao(descricao);
        item.setPreco(preco);
        item.setSecao(secao);
        item.setDisponivel(disponivel);
        item.setPratoDoDia(pratoDoDia);
        itemRepositorio.salvar(item);
    }

    public void removerItem(String idRestaurante, String idItem) throws DadoInvalidoException, PersistenciaException {
        buscarItemDoRestaurante(idRestaurante, idItem);
        itemRepositorio.remover(idItem.trim());
    }

    public void alterarDisponibilidade(String idRestaurante, String idItem, boolean disponivel) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = buscarItemDoRestaurante(idRestaurante, idItem);
        item.setDisponivel(disponivel);
        itemRepositorio.salvar(item);
    }

    public void marcarPratoDoDia(String idRestaurante, String idItem, boolean pratoDoDia) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = buscarItemDoRestaurante(idRestaurante, idItem);
        item.setPratoDoDia(pratoDoDia);
        itemRepositorio.salvar(item);
    }

    public List<ItemCardapio> listarItens(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        String idLimpo = validarIdRestaurante(idRestaurante);
        List<ItemCardapio> todos = itemRepositorio.listarTodos();
        List<ItemCardapio> doRestaurante = new ArrayList<>();
        for (ItemCardapio item : todos) {
            if (idLimpo.equals(item.getIdRestaurante())) {
                doRestaurante.add(item);
            }
        }
        return doRestaurante;
    }

    public List<ItemCardapio> listarPratosDoDia(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        List<ItemCardapio> itensRestaurante = listarItens(idRestaurante);
        List<ItemCardapio> destaque = new ArrayList<>();
        for (ItemCardapio item : itensRestaurante) {
            if (item.isPratoDoDia()) {
                destaque.add(item);
            }
        }
        return destaque;
    }

    public Map<String, List<ItemCardapio>> organizarPorSecao(String idRestaurante) throws DadoInvalidoException, PersistenciaException {
        List<ItemCardapio> itensRestaurante = listarItens(idRestaurante);
        Map<String, List<ItemCardapio>> secoes = new LinkedHashMap<>();
        for (ItemCardapio item : itensRestaurante) {
            if (!secoes.containsKey(item.getSecao())) {
                secoes.put(item.getSecao(), new ArrayList<>());
            }
            secoes.get(item.getSecao()).add(item);
        }
        return secoes;
    }

    private ItemCardapio buscarItemDoRestaurante(String idRestaurante, String idItem) throws DadoInvalidoException, PersistenciaException {
        String idRestauranteLimpo = validarIdRestaurante(idRestaurante);
        if (idItem == null || idItem.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do item e obrigatorio.");
        }
        ItemCardapio item = itemRepositorio.buscarPorId(idItem.trim());
        if (item == null) {
            throw new DadoInvalidoException("Item do cardapio nao encontrado.");
        }
        if (!idRestauranteLimpo.equals(item.getIdRestaurante())) {
            throw new DadoInvalidoException("Este item nao pertence a este restaurante.");
        }
        return item;
    }

    private String validarIdRestaurante(String idRestaurante) throws DadoInvalidoException {
        if (idRestaurante == null || idRestaurante.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do restaurante e obrigatorio.");
        }
        return idRestaurante.trim();
    }
}
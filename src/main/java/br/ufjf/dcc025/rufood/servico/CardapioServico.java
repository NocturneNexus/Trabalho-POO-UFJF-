/* Autor - Estêvão Incerti Almeida - 202565027AC */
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
            String nome,
            String descricao,
            double preco,
            String secao,
            boolean disponivel,
            boolean pratoDoDia
    ) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = new ItemCardapio(null, nome, descricao, preco, secao, disponivel, pratoDoDia);
        itemRepositorio.salvar(item);
        return item;
    }

    public void editarItem(
            String idItem,
            String nome,
            String descricao,
            double preco,
            String secao,
            boolean disponivel,
            boolean pratoDoDia
    ) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = buscarItemObrigatorio(idItem);
        item.setNome(nome);
        item.setDescricao(descricao);
        item.setPreco(preco);
        item.setSecao(secao);
        item.setDisponivel(disponivel);
        item.setPratoDoDia(pratoDoDia);
        itemRepositorio.salvar(item);
    }

    public void removerItem(String idItem) throws DadoInvalidoException, PersistenciaException {
        buscarItemObrigatorio(idItem);
        itemRepositorio.remover(idItem.trim());
    }

    public void alterarDisponibilidade(String idItem, boolean disponivel) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = buscarItemObrigatorio(idItem);
        item.setDisponivel(disponivel);
        itemRepositorio.salvar(item);
    }

    public void marcarPratoDoDia(String idItem, boolean pratoDoDia) throws DadoInvalidoException, PersistenciaException {
        ItemCardapio item = buscarItemObrigatorio(idItem);
        item.setPratoDoDia(pratoDoDia);
        itemRepositorio.salvar(item);
    }

    public List<ItemCardapio> listarItens() throws PersistenciaException {
        return itemRepositorio.listarTodos();
    }

    public List<ItemCardapio> listarPratosDoDia() throws PersistenciaException {
        List<ItemCardapio> todos = itemRepositorio.listarTodos();
        List<ItemCardapio> destaque = new ArrayList<>();
        for (ItemCardapio item : todos) {
            if (item.isPratoDoDia()) {
                destaque.add(item);
            }
        }
        return destaque;
    }

    public Map<String, List<ItemCardapio>> organizarPorSecao() throws PersistenciaException {
        List<ItemCardapio> todos = itemRepositorio.listarTodos();
        Map<String, List<ItemCardapio>> secoes = new LinkedHashMap<>();
        for (ItemCardapio item : todos) {
            secoes.computeIfAbsent(item.getSecao(), chave -> new ArrayList<>()).add(item);
        }
        return secoes;
    }

    private ItemCardapio buscarItemObrigatorio(String idItem) throws DadoInvalidoException, PersistenciaException {
        if (idItem == null || idItem.trim().isEmpty()) {
            throw new DadoInvalidoException("O identificador do item e obrigatorio.");
        }
        ItemCardapio item = itemRepositorio.buscarPorId(idItem.trim());
        if (item == null) {
            throw new DadoInvalidoException("Item do cardapio nao encontrado.");
        }
        return item;
    }
}
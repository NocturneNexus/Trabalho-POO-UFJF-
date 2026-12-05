/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.ItemCardapio;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ItemCardapioRepositorio implements Repositorio<ItemCardapio> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/itens.txt";

    public ItemCardapioRepositorio() {
    }

    @Override
    public void salvar(ItemCardapio entidade) throws PersistenciaException {
        if (entidade == null) {
            throw new PersistenciaException("Item de cardapio invalido para salvar.");
        }
        List<ItemCardapio> itens = listarTodos();
        boolean atualizado = false;
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getId().equals(entidade.getId())) {
                itens.set(i, entidade);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            itens.add(entidade);
        }
        escreverTodos(itens);
    }

    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Identificador de item invalido para remocao.");
        }
        List<ItemCardapio> itens = listarTodos();
        List<ItemCardapio> restantes = new ArrayList<>();
        for (ItemCardapio item : itens) {
            if (!item.getId().equals(id.trim())) {
                restantes.add(item);
            }
        }
        escreverTodos(restantes);
    }

    @Override
    public List<ItemCardapio> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<ItemCardapio> itens = new ArrayList<>();
        if (!arquivo.exists()) {
            return itens;
        }
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                itens.add(converterLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler itens do cardapio.");
        }
        return itens;
    }

    @Override
    public ItemCardapio buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<ItemCardapio> itens = listarTodos();
        for (ItemCardapio item : itens) {
            if (item.getId().equals(id.trim())) {
                return item;
            }
        }
        return null;
    }

    private void escreverTodos(List<ItemCardapio> itens) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (ItemCardapio item : itens) {
                escritor.write(formatarLinha(item));
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar itens do cardapio.");
        }
    }

    private void garantirPasta() throws PersistenciaException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Nao foi possivel criar a pasta dados.");
        }
    }

    private String formatarLinha(ItemCardapio item) {
        return item.getId() + ";"
                + item.getIdRestaurante() + ";"
                + item.getNome() + ";"
                + item.getDescricao() + ";"
                + item.getPreco() + ";"
                + item.getSecao() + ";"
                + item.isDisponivel() + ";"
                + item.isPratoDoDia();
    }

    private ItemCardapio converterLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 8) {
            throw new DadoInvalidoException("Linha de item de cardapio invalida.");
        }
        return new ItemCardapio(
                partes[0],
                partes[1],
                partes[2],
                partes[3],
                Double.parseDouble(partes[4].trim()),
                partes[5],
                Boolean.parseBoolean(partes[6].trim()),
                Boolean.parseBoolean(partes[7].trim())
        );
    }
}
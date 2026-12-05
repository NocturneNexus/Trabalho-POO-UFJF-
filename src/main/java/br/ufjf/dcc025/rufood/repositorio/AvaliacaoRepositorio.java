/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Avaliacao;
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

public class AvaliacaoRepositorio implements Repositorio<Avaliacao> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/avaliacoes.txt";
    private static final String SEPARADOR_CHAVE = "/";

    public static String chave(String idAvaliado, String idPedido) {
        return idAvaliado + SEPARADOR_CHAVE + idPedido;
    }

    @Override
    public void salvar(Avaliacao entidade) throws PersistenciaException {
        if (entidade == null) {
            throw new PersistenciaException("Avaliacao invalida para salvar.");
        }
        String chaveNova = chave(entidade.getIdAvaliado(), entidade.getIdPedido());
        List<Avaliacao> avaliacoes = listarTodos();
        boolean atualizado = false;
        for (int i = 0; i < avaliacoes.size(); i++) {
            Avaliacao atual = avaliacoes.get(i);
            if (chave(atual.getIdAvaliado(), atual.getIdPedido()).equals(chaveNova)) {
                avaliacoes.set(i, entidade);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            avaliacoes.add(entidade);
        }
        escreverTodos(avaliacoes);
    }

    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Identificador de avaliacao invalido para remocao.");
        }
        List<Avaliacao> avaliacoes = listarTodos();
        List<Avaliacao> restantes = new ArrayList<>();
        for (Avaliacao avaliacao : avaliacoes) {
            if (!chave(avaliacao.getIdAvaliado(), avaliacao.getIdPedido()).equals(id.trim())) {
                restantes.add(avaliacao);
            }
        }
        escreverTodos(restantes);
    }

    @Override
    public List<Avaliacao> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<Avaliacao> avaliacoes = new ArrayList<>();
        if (!arquivo.exists()) {
            return avaliacoes;
        }
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                avaliacoes.add(converterLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler avaliacoes do arquivo.");
        }
        return avaliacoes;
    }

    @Override
    public Avaliacao buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<Avaliacao> avaliacoes = listarTodos();
        for (Avaliacao avaliacao : avaliacoes) {
            if (chave(avaliacao.getIdAvaliado(), avaliacao.getIdPedido()).equals(id.trim())) {
                return avaliacao;
            }
        }
        return null;
    }

    private void escreverTodos(List<Avaliacao> avaliacoes) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Avaliacao avaliacao : avaliacoes) {
                escritor.write(formatarLinha(avaliacao));
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar avaliacoes no arquivo.");
        }
    }

    private void garantirPasta() throws PersistenciaException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Nao foi possivel criar a pasta dados.");
        }
    }

    private String formatarLinha(Avaliacao avaliacao) {
        return avaliacao.getIdAvaliado() + ";"
                + avaliacao.getIdPedido() + ";"
                + avaliacao.getEstrelas();
    }

    private Avaliacao converterLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 3) {
            throw new DadoInvalidoException("Linha de avaliacao invalida.");
        }
        return new Avaliacao(
                partes[0],
                partes[1],
                Integer.parseInt(partes[2].trim())
        );
    }
}

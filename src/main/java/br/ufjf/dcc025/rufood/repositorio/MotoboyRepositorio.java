/* Autor - Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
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

/**
 * Salva e recupera os motoboys no arquivo dados/motoboys.txt.
 * As avaliações não são gravadas aqui, pois ficam em avaliacoes.txt.
 */
public class MotoboyRepositorio implements Repositorio<Motoboy> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/motoboys.txt";

    public MotoboyRepositorio() {
    }

    // Atualiza o motoboy se o id já existir; caso contrário, adiciona
    @Override
    public void salvar(Motoboy entidade) throws PersistenciaException {
        if (entidade == null) {
            throw new PersistenciaException("Motoboy invalido para salvar.");
        }
        List<Motoboy> motoboys = listarTodos();
        boolean atualizado = false;
        for (int i = 0; i < motoboys.size(); i++) {
            if (motoboys.get(i).getId().equals(entidade.getId())) {
                motoboys.set(i, entidade);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            motoboys.add(entidade);
        }
        escreverTodos(motoboys);
    }

    // Regrava o arquivo sem o motoboy do id informado
    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Identificador de motoboy invalido para remocao.");
        }
        List<Motoboy> motoboys = listarTodos();
        List<Motoboy> restantes = new ArrayList<>();
        for (Motoboy m : motoboys) {
            if (!m.getId().equals(id.trim())) {
                restantes.add(m);
            }
        }
        escreverTodos(restantes);
    }

    // Lê o arquivo linha a linha; se ele ainda não existir, devolve lista vazia
    @Override
    public List<Motoboy> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<Motoboy> motoboys = new ArrayList<>();
        if (!arquivo.exists()) {
            return motoboys;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                motoboys.add(parseLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler motoboys do arquivo.");
        }
        return motoboys;
    }

    // Devolve null quando nenhum motoboy tem o id informado
    @Override
    public Motoboy buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<Motoboy> motoboys = listarTodos();
        for (Motoboy m : motoboys) {
            if (m.getId().equals(id.trim())) {
                return m;
            }
        }
        return null;
    }

    private void escreverTodos(List<Motoboy> motoboys) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Motoboy m : motoboys) {
                writer.write(formatarLinha(m));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar motoboys no arquivo.");
        }
    }

    private void garantirPasta() throws PersistenciaException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Nao foi possivel criar a pasta dados.");
        }
    }

    // Ordem: id;nome;email;senha;descricaoEndereco;x;y;cpf;disponivel;freteMinimo;volumeMaximo
    private String formatarLinha(Motoboy m) {
        Endereco end = m.getEndereco();
        String descEnd = (end != null && end.getDescricao() != null) ? end.getDescricao() : "";
        int x = (end != null) ? end.getX() : 0;
        int y = (end != null) ? end.getY() : 0;
        return m.getId() + ";"
                + m.getNome() + ";"
                + m.getEmail() + ";"
                + m.getSenha() + ";"
                + descEnd + ";"
                + x + ";"
                + y + ";"
                + m.getCpf() + ";"
                + m.isDisponivel() + ";"
                + m.getFreteMinimo() + ";"
                + m.getVolumeMaximo();
    }

    // Reconstrói o motoboy a partir de uma linha do arquivo
    private Motoboy parseLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 11) {
            throw new DadoInvalidoException("Linha de motoboy invalida.");
        }
        Endereco endereco = new Endereco(
                partes[4],
                Integer.parseInt(partes[5].trim()),
                Integer.parseInt(partes[6].trim())
        );
        return new Motoboy(
                partes[0],
                partes[1],
                partes[2],
                partes[3],
                endereco,
                partes[7],
                Boolean.parseBoolean(partes[8].trim()),
                Double.parseDouble(partes[9].trim()),
                Integer.parseInt(partes[10].trim())
        );
    }
}
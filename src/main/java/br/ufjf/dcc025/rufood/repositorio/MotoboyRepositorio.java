/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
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

public class MotoboyRepositorio implements Repositorio<Motoboy> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/motoboys.txt";

    public MotoboyRepositorio() {
    }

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

    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Identificador de motoboy invalido para remocao.");
        }
        List<Motoboy> motoboys = listarTodos();
        List<Motoboy> restantes = new ArrayList<>();
        for (Motoboy motoboy : motoboys) {
            if (!motoboy.getId().equals(id.trim())) {
                restantes.add(motoboy);
            }
        }
        escreverTodos(restantes);
    }

    @Override
    public List<Motoboy> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<Motoboy> motoboys = new ArrayList<>();
        if (!arquivo.exists()) {
            return motoboys;
        }
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                motoboys.add(converterLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler motoboys do arquivo.");
        }
        return motoboys;
    }

    @Override
    public Motoboy buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<Motoboy> motoboys = listarTodos();
        for (Motoboy motoboy : motoboys) {
            if (motoboy.getId().equals(id.trim())) {
                return motoboy;
            }
        }
        return null;
    }

    private void escreverTodos(List<Motoboy> motoboys) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Motoboy motoboy : motoboys) {
                escritor.write(formatarLinha(motoboy));
                escritor.newLine();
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

    private String formatarLinha(Motoboy motoboy) {
        Endereco endereco = motoboy.getEndereco();
        String descricaoEndereco = (endereco != null && endereco.getDescricao() != null) ? endereco.getDescricao() : "";
        int x = (endereco != null) ? endereco.getX() : 0;
        int y = (endereco != null) ? endereco.getY() : 0;
        return motoboy.getId() + ";"
                + motoboy.getNome() + ";"
                + motoboy.getEmail() + ";"
                + motoboy.getSenha() + ";"
                + descricaoEndereco + ";"
                + x + ";"
                + y + ";"
                + motoboy.getCpf() + ";"
                + motoboy.isDisponivel() + ";"
                + motoboy.getFreteMinimo() + ";"
                + motoboy.getVolumeMaximo();
    }

    private Motoboy converterLinha(String linha) throws DadoInvalidoException {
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
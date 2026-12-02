/* Autor - Estêvão Incerti Almeida - 202565027AC */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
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

public class RestauranteRepositorio implements Repositorio<Restaurante> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/restaurantes.txt";

    public RestauranteRepositorio() {
    }

    @Override
    public void salvar(Restaurante entidade) throws PersistenciaException {
        if (entidade == null) {
            throw new PersistenciaException("Restaurante invalido para salvar.");
        }
        List<Restaurante> restaurantes = listarTodos();
        boolean atualizado = false;
        for (int i = 0; i < restaurantes.size(); i++) {
            if (restaurantes.get(i).getId().equals(entidade.getId())) {
                restaurantes.set(i, entidade);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            restaurantes.add(entidade);
        }
        escreverTodos(restaurantes);
    }

    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Identificador de restaurante invalido para remocao.");
        }
        List<Restaurante> restaurantes = listarTodos();
        List<Restaurante> restantes = new ArrayList<>();
        for (Restaurante r : restaurantes) {
            if (!r.getId().equals(id.trim())) {
                restantes.add(r);
            }
        }
        escreverTodos(restantes);
    }

    @Override
    public List<Restaurante> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<Restaurante> restaurantes = new ArrayList<>();
        if (!arquivo.exists()) {
            return restaurantes;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                restaurantes.add(parseLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler restaurantes do arquivo.");
        }
        return restaurantes;
    }

    @Override
    public Restaurante buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<Restaurante> restaurantes = listarTodos();
        for (Restaurante r : restaurantes) {
            if (r.getId().equals(id.trim())) {
                return r;
            }
        }
        return null;
    }

    private void escreverTodos(List<Restaurante> restaurantes) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Restaurante r : restaurantes) {
                writer.write(formatarLinha(r));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar restaurantes no arquivo.");
        }
    }

    private void garantirPasta() throws PersistenciaException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Nao foi possivel criar a pasta dados.");
        }
    }

    private String formatarLinha(Restaurante r) {
        Endereco end = r.getEndereco();
        String descEnd = (end != null && end.getDescricao() != null) ? end.getDescricao() : "";
        int x = (end != null) ? end.getX() : 0;
        int y = (end != null) ? end.getY() : 0;
        return r.getId() + ";"
                + r.getNome() + ";"
                + r.getEmail() + ";"
                + r.getSenha() + ";"
                + descEnd + ";"
                + x + ";"
                + y + ";"
                + r.getCnpj() + ";"
                + r.getTipoComida() + ";"
                + r.getHorarioFuncionamento() + ";"
                + r.isAberto() + ";"
                + r.getLimitePedidos();
    }

    private Restaurante parseLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 12) {
            throw new DadoInvalidoException("Linha de restaurante invalida.");
        }
        Endereco endereco = new Endereco(
                partes[4],
                Integer.parseInt(partes[5].trim()),
                Integer.parseInt(partes[6].trim())
        );
        return new Restaurante(
                partes[0],
                partes[1],
                partes[2],
                partes[3],
                endereco,
                partes[7],
                partes[8],
                partes[9],
                Boolean.parseBoolean(partes[10].trim()),
                Integer.parseInt(partes[11].trim())
        );
    }
}
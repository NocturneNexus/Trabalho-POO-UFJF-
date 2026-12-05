/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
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
        for (Restaurante restaurante : restaurantes) {
            if (!restaurante.getId().equals(id.trim())) {
                restantes.add(restaurante);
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
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                restaurantes.add(converterLinha(linha));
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
        for (Restaurante restaurante : restaurantes) {
            if (restaurante.getId().equals(id.trim())) {
                return restaurante;
            }
        }
        return null;
    }

    private void escreverTodos(List<Restaurante> restaurantes) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Restaurante restaurante : restaurantes) {
                escritor.write(formatarLinha(restaurante));
                escritor.newLine();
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

    private String formatarLinha(Restaurante restaurante) {
        Endereco endereco = restaurante.getEndereco();
        String descricaoEndereco = (endereco != null && endereco.getDescricao() != null) ? endereco.getDescricao() : "";
        int x = (endereco != null) ? endereco.getX() : 0;
        int y = (endereco != null) ? endereco.getY() : 0;
        return restaurante.getId() + ";"
                + restaurante.getNome() + ";"
                + restaurante.getEmail() + ";"
                + restaurante.getSenha() + ";"
                + descricaoEndereco + ";"
                + x + ";"
                + y + ";"
                + restaurante.getCnpj() + ";"
                + restaurante.getTipoComida() + ";"
                + restaurante.getHorarioFuncionamento() + ";"
                + restaurante.isAberto() + ";"
                + restaurante.getLimitePedidos();
    }

    private Restaurante converterLinha(String linha) throws DadoInvalidoException {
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
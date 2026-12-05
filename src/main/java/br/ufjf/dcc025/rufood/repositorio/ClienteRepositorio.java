/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Endereco;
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

public class ClienteRepositorio implements Repositorio<Cliente> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/clientes.txt";

    @Override
    public void salvar(Cliente entidade) throws PersistenciaException {
        if (entidade == null) {
            throw new PersistenciaException("Cliente invalido para salvar.");
        }
        List<Cliente> clientes = listarTodos();
        boolean atualizado = false;
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId().equals(entidade.getId())) {
                clientes.set(i, entidade);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            clientes.add(entidade);
        }
        escreverTodos(clientes);
    }

    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Identificador de cliente invalido para remocao.");
        }
        List<Cliente> clientes = listarTodos();
        List<Cliente> restantes = new ArrayList<>();
        for (Cliente cliente : clientes) {
            if (!cliente.getId().equals(id.trim())) {
                restantes.add(cliente);
            }
        }
        escreverTodos(restantes);
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<Cliente> clientes = new ArrayList<>();
        if (!arquivo.exists()) {
            return clientes;
        }
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                clientes.add(converterLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler clientes do arquivo.");
        }
        return clientes;
    }

    @Override
    public Cliente buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<Cliente> clientes = listarTodos();
        for (Cliente cliente : clientes) {
            if (cliente.getId().equals(id.trim())) {
                return cliente;
            }
        }
        return null;
    }

    private void escreverTodos(List<Cliente> clientes) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Cliente cliente : clientes) {
                escritor.write(formatarLinha(cliente));
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar clientes no arquivo.");
        }
    }

    private void garantirPasta() throws PersistenciaException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Nao foi possivel criar a pasta dados.");
        }
    }

    private String formatarLinha(Cliente cliente) {
        Endereco endereco = cliente.getEndereco();
        return cliente.getId() + ";"
                + cliente.getNome() + ";"
                + cliente.getEmail() + ";"
                + cliente.getSenha() + ";"
                + endereco.getDescricao() + ";"
                + endereco.getX() + ";"
                + endereco.getY() + ";"
                + cliente.getCpf() + ";"
                + cliente.getSaldo();
    }

    private Cliente converterLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 9) {
            throw new DadoInvalidoException("Linha de cliente invalida.");
        }
        Endereco endereco = new Endereco(
                partes[4],
                Integer.parseInt(partes[5].trim()),
                Integer.parseInt(partes[6].trim())
        );
        return new Cliente(
                partes[0],
                partes[1],
                partes[2],
                partes[3],
                endereco,
                partes[7],
                Double.parseDouble(partes[8].trim())
        );
    }
}

/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.enums.TipoDesconto;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Cupom;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CupomRepositorio implements Repositorio<Cupom> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/cupons.txt";

    public CupomRepositorio() {
    }

    @Override
    public void salvar(Cupom entidade) throws PersistenciaException {
        if (entidade == null) {
            throw new PersistenciaException("Cupom invalido para salvar.");
        }
        List<Cupom> cupons = listarTodos();
        boolean atualizado = false;
        for (int i = 0; i < cupons.size(); i++) {
            Cupom atual = cupons.get(i);
            if (mesmoCupomNoRestaurante(atual, entidade.getCodigo(), entidade.getIdRestaurante())) {
                cupons.set(i, entidade);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            cupons.add(entidade);
        }
        escreverTodos(cupons);
    }

    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Codigo de cupom invalido para remocao.");
        }
        List<Cupom> cupons = listarTodos();
        List<Cupom> restantes = new ArrayList<>();
        for (Cupom cupom : cupons) {
            if (!cupom.getCodigo().equalsIgnoreCase(id.trim())) {
                restantes.add(cupom);
            }
        }
        escreverTodos(restantes);
    }

    @Override
    public List<Cupom> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<Cupom> cupons = new ArrayList<>();
        if (!arquivo.exists()) {
            return cupons;
        }
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                cupons.add(converterLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | DateTimeParseException | IllegalArgumentException e) {
            throw new PersistenciaException("Erro ao ler cupons do arquivo.");
        }
        return cupons;
    }

    @Override
    public Cupom buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<Cupom> cupons = listarTodos();
        for (Cupom cupom : cupons) {
            if (cupom.getCodigo().equalsIgnoreCase(id.trim())) {
                return cupom;
            }
        }
        return null;
    }

    public Cupom buscarPorCodigoERestaurante(String codigo, String idRestaurante) throws PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty() || idRestaurante == null || idRestaurante.trim().isEmpty()) {
            return null;
        }
        List<Cupom> cupons = listarTodos();
        for (Cupom cupom : cupons) {
            if (mesmoCupomNoRestaurante(cupom, codigo.trim(), idRestaurante.trim())) {
                return cupom;
            }
        }
        return null;
    }

    private boolean mesmoCupomNoRestaurante(Cupom cupom, String codigo, String idRestaurante) {
        if (cupom == null || cupom.getCodigo() == null || cupom.getIdRestaurante() == null || codigo == null || idRestaurante == null) {
            return false;
        }
        return cupom.getCodigo().equalsIgnoreCase(codigo.trim()) && cupom.getIdRestaurante().equals(idRestaurante.trim());
    }

    private void escreverTodos(List<Cupom> cupons) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Cupom cupom : cupons) {
                escritor.write(formatarLinha(cupom));
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar cupons no arquivo.");
        }
    }

    private void garantirPasta() throws PersistenciaException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Nao foi possivel criar a pasta dados.");
        }
    }

    private String formatarLinha(Cupom cupom) {
        return cupom.getCodigo() + ";"
                + cupom.getTipo().name() + ";"
                + cupom.getValor() + ";"
                + cupom.getValidade().toString() + ";"
                + cupom.getIdRestaurante();
    }

    private Cupom converterLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 5) {
            throw new DadoInvalidoException("Linha de cupom invalida.");
        }
        return new Cupom(
                partes[0],
                TipoDesconto.valueOf(partes[1].trim()),
                Double.parseDouble(partes[2].trim()),
                LocalDate.parse(partes[3].trim()),
                partes[4]
        );
    }
}
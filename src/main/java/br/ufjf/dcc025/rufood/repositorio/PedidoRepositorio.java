/* Autor - Estêvão Incerti Almeida - 202565027AC */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.enums.TipoDesconto;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Cupom;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.ItemCardapio;
import br.ufjf.dcc025.rufood.modelo.ItemPedido;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
import br.ufjf.dcc025.rufood.modelo.Pedido;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class PedidoRepositorio implements Repositorio<Pedido> {
    private static final String PASTA_DADOS = "dados";
    private static final String ARQUIVO = "dados/pedidos.txt";

    public PedidoRepositorio() {
    }

    @Override
    public void salvar(Pedido entidade) throws PersistenciaException {
        if (entidade == null) {
            throw new PersistenciaException("Pedido invalido para salvar.");
        }
        List<Pedido> pedidos = listarTodos();
        boolean atualizado = false;
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId().equals(entidade.getId())) {
                pedidos.set(i, entidade);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            pedidos.add(entidade);
        }
        escreverTodos(pedidos);
    }

    @Override
    public void remover(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            throw new PersistenciaException("Identificador de pedido invalido para remocao.");
        }
        List<Pedido> pedidos = listarTodos();
        List<Pedido> restantes = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (!pedido.getId().equals(id.trim())) {
                restantes.add(pedido);
            }
        }
        escreverTodos(restantes);
    }

    @Override
    public List<Pedido> listarTodos() throws PersistenciaException {
        garantirPasta();
        File arquivo = new File(ARQUIVO);
        List<Pedido> pedidos = new ArrayList<>();
        if (!arquivo.exists()) {
            return pedidos;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                pedidos.add(parseLinha(linha));
            }
        } catch (IOException | DadoInvalidoException | DateTimeParseException | IllegalArgumentException e) {
            throw new PersistenciaException("Erro ao ler pedidos do arquivo.");
        }
        return pedidos;
    }

    @Override
    public Pedido buscarPorId(String id) throws PersistenciaException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        List<Pedido> pedidos = listarTodos();
        for (Pedido pedido : pedidos) {
            if (pedido.getId().equals(id.trim())) {
                return pedido;
            }
        }
        return null;
    }

    private void escreverTodos(List<Pedido> pedidos) throws PersistenciaException {
        garantirPasta();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Pedido pedido : pedidos) {
                writer.write(formatarLinha(pedido));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar pedidos no arquivo.");
        }
    }

    private void garantirPasta() throws PersistenciaException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Nao foi possivel criar a pasta dados.");
        }
    }

    private String formatarLinha(Pedido pedido) {
        Cliente c = pedido.getCliente();
        Endereco endC = c.getEndereco();
        Restaurante r = pedido.getRestaurante();
        Endereco endR = r.getEndereco();
        Motoboy m = pedido.getMotoboy();
        String idMotoboy = (m != null) ? m.getId() : "";
        String nomeMotoboy = (m != null) ? m.getNome() : "";
        String emailMotoboy = (m != null) ? m.getEmail() : "";
        String senhaMotoboy = (m != null) ? m.getSenha() : "";
        String descEndM = (m != null && m.getEndereco() != null) ? m.getEndereco().getDescricao() : "";
        int xM = (m != null && m.getEndereco() != null) ? m.getEndereco().getX() : 0;
        int yM = (m != null && m.getEndereco() != null) ? m.getEndereco().getY() : 0;
        String cpfM = (m != null) ? m.getCpf() : "";
        boolean dispM = (m != null) && m.isDisponivel();
        double freteMinM = (m != null) ? m.getFreteMinimo() : 0.0;
        int volMaxM = (m != null) ? m.getVolumeMaximo() : 1;

        Cupom cupom = pedido.getCupom();
        String codCupom = (cupom != null) ? cupom.getCodigo() : "";
        String tipoCupom = (cupom != null) ? cupom.getTipo().name() : "";
        String valCupom = (cupom != null) ? String.valueOf(cupom.getValor()) : "";
        String valDataCupom = (cupom != null) ? cupom.getValidade().toString() : "";
        String restCupom = (cupom != null) ? cupom.getIdRestaurante() : "";

        StringBuilder itensStr = new StringBuilder();
        List<ItemPedido> itens = pedido.getItens();
        for (int i = 0; i < itens.size(); i++) {
            ItemPedido ip = itens.get(i);
            ItemCardapio ic = ip.getItem();
            if (i > 0) {
                itensStr.append("|");
            }
            itensStr.append(ic.getId()).append(",")
                    .append(ic.getNome()).append(",")
                    .append(ic.getDescricao()).append(",")
                    .append(ic.getPreco()).append(",")
                    .append(ic.getSecao()).append(",")
                    .append(ic.isDisponivel()).append(",")
                    .append(ic.isPratoDoDia()).append(",")
                    .append(ip.getQuantidade());
        }

        return pedido.getId() + ";"
                + c.getId() + ";"
                + c.getNome() + ";"
                + c.getEmail() + ";"
                + c.getSenha() + ";"
                + endC.getDescricao() + ";"
                + endC.getX() + ";"
                + endC.getY() + ";"
                + c.getCpf() + ";"
                + c.getSaldo() + ";"
                + r.getId() + ";"
                + r.getNome() + ";"
                + r.getEmail() + ";"
                + r.getSenha() + ";"
                + endR.getDescricao() + ";"
                + endR.getX() + ";"
                + endR.getY() + ";"
                + r.getCnpj() + ";"
                + r.getTipoComida() + ";"
                + r.getHorarioFuncionamento() + ";"
                + r.isAberto() + ";"
                + r.getLimitePedidos() + ";"
                + idMotoboy + ";"
                + nomeMotoboy + ";"
                + emailMotoboy + ";"
                + senhaMotoboy + ";"
                + descEndM + ";"
                + xM + ";"
                + yM + ";"
                + cpfM + ";"
                + dispM + ";"
                + freteMinM + ";"
                + volMaxM + ";"
                + itensStr + ";"
                + codCupom + ";"
                + tipoCupom + ";"
                + valCupom + ";"
                + valDataCupom + ";"
                + restCupom + ";"
                + pedido.getSituacao().name() + ";"
                + pedido.getCodigoEntrega() + ";"
                + pedido.getFrete() + ";"
                + pedido.getGorjeta();
    }

    private Pedido parseLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 43) {
            throw new DadoInvalidoException("Linha de pedido invalida.");
        }
        Endereco endC = new Endereco(partes[5], Integer.parseInt(partes[6].trim()), Integer.parseInt(partes[7].trim()));
        Cliente cliente = new Cliente(partes[1], partes[2], partes[3], partes[4], endC, partes[8], Double.parseDouble(partes[9].trim()));

        Endereco endR = new Endereco(partes[14], Integer.parseInt(partes[15].trim()), Integer.parseInt(partes[16].trim()));
        Restaurante restaurante = new Restaurante(
                partes[10], partes[11], partes[12], partes[13], endR,
                partes[17], partes[18], partes[19],
                Boolean.parseBoolean(partes[20].trim()),
                Integer.parseInt(partes[21].trim())
        );

        Motoboy motoboy = null;
        if (!partes[22].trim().isEmpty()) {
            Endereco endM = new Endereco(
                    partes[26].trim().isEmpty() ? "Endereco motoboy" : partes[26],
                    Integer.parseInt(partes[27].trim()),
                    Integer.parseInt(partes[28].trim())
            );
            motoboy = new Motoboy(
                    partes[22], partes[23], partes[24], partes[25], endM,
                    partes[29],
                    Boolean.parseBoolean(partes[30].trim()),
                    Double.parseDouble(partes[31].trim()),
                    Integer.parseInt(partes[32].trim())
            );
        }

        List<ItemPedido> itens = new ArrayList<>();
        if (!partes[33].trim().isEmpty()) {
            String[] blocosItens = partes[33].split("\\|");
            for (String bloco : blocosItens) {
                String[] campos = bloco.split(",", -1);
                if (campos.length < 8) {
                    throw new DadoInvalidoException("Item de pedido invalido.");
                }
                ItemCardapio ic = new ItemCardapio(
                        campos[0], partes[10], campos[1], campos[2],
                        Double.parseDouble(campos[3].trim()),
                        campos[4],
                        Boolean.parseBoolean(campos[5].trim()),
                        Boolean.parseBoolean(campos[6].trim())
                );
                itens.add(new ItemPedido(ic, Integer.parseInt(campos[7].trim())));
            }
        }

        Cupom cupom = null;
        if (!partes[34].trim().isEmpty()) {
            cupom = new Cupom(
                    partes[34],
                    TipoDesconto.valueOf(partes[35].trim()),
                    Double.parseDouble(partes[36].trim()),
                    LocalDate.parse(partes[37].trim()),
                    partes[38]
            );
        }

        return new Pedido(
                partes[0],
                cliente,
                restaurante,
                motoboy,
                itens,
                cupom,
                SituacaoPedido.valueOf(partes[39].trim()),
                partes[40],
                Double.parseDouble(partes[41].trim()),
                Double.parseDouble(partes[42].trim())
        );
    }
}
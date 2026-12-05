/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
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
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                pedidos.add(converterLinha(linha));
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
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8))) {
            for (Pedido pedido : pedidos) {
                escritor.write(formatarLinha(pedido));
                escritor.newLine();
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
        Cliente cliente = pedido.getCliente();
        Endereco enderecoCliente = cliente.getEndereco();
        Restaurante restaurante = pedido.getRestaurante();
        Endereco enderecoRestaurante = restaurante.getEndereco();
        Motoboy motoboy = pedido.getMotoboy();
        String idMotoboy = (motoboy != null) ? motoboy.getId() : "";
        String nomeMotoboy = (motoboy != null) ? motoboy.getNome() : "";
        String emailMotoboy = (motoboy != null) ? motoboy.getEmail() : "";
        String senhaMotoboy = (motoboy != null) ? motoboy.getSenha() : "";
        String descricaoEnderecoMotoboy = (motoboy != null && motoboy.getEndereco() != null) ? motoboy.getEndereco().getDescricao() : "";
        int xMotoboy = (motoboy != null && motoboy.getEndereco() != null) ? motoboy.getEndereco().getX() : 0;
        int yMotoboy = (motoboy != null && motoboy.getEndereco() != null) ? motoboy.getEndereco().getY() : 0;
        String cpfMotoboy = (motoboy != null) ? motoboy.getCpf() : "";
        boolean disponivelMotoboy = (motoboy != null) && motoboy.isDisponivel();
        double freteMinimoMotoboy = (motoboy != null) ? motoboy.getFreteMinimo() : 0.0;
        int volumeMaximoMotoboy = (motoboy != null) ? motoboy.getVolumeMaximo() : 1;

        Cupom cupom = pedido.getCupom();
        String codigoCupom = (cupom != null) ? cupom.getCodigo() : "";
        String tipoCupom = (cupom != null) ? cupom.getTipo().name() : "";
        String valorCupom = (cupom != null) ? String.valueOf(cupom.getValor()) : "";
        String validadeCupom = (cupom != null) ? cupom.getValidade().toString() : "";
        String restauranteCupom = (cupom != null) ? cupom.getIdRestaurante() : "";

        StringBuilder itensTexto = new StringBuilder();
        List<ItemPedido> itens = pedido.getItens();
        for (int i = 0; i < itens.size(); i++) {
            ItemPedido itemPedido = itens.get(i);
            ItemCardapio itemCardapio = itemPedido.getItem();
            if (i > 0) {
                itensTexto.append("|");
            }
            itensTexto.append(itemCardapio.getId()).append(",")
                    .append(itemCardapio.getNome()).append(",")
                    .append(itemCardapio.getDescricao()).append(",")
                    .append(itemCardapio.getPreco()).append(",")
                    .append(itemCardapio.getSecao()).append(",")
                    .append(itemCardapio.isDisponivel()).append(",")
                    .append(itemCardapio.isPratoDoDia()).append(",")
                    .append(itemPedido.getQuantidade());
        }

        return pedido.getId() + ";"
                + cliente.getId() + ";"
                + cliente.getNome() + ";"
                + cliente.getEmail() + ";"
                + cliente.getSenha() + ";"
                + enderecoCliente.getDescricao() + ";"
                + enderecoCliente.getX() + ";"
                + enderecoCliente.getY() + ";"
                + cliente.getCpf() + ";"
                + cliente.getSaldo() + ";"
                + restaurante.getId() + ";"
                + restaurante.getNome() + ";"
                + restaurante.getEmail() + ";"
                + restaurante.getSenha() + ";"
                + enderecoRestaurante.getDescricao() + ";"
                + enderecoRestaurante.getX() + ";"
                + enderecoRestaurante.getY() + ";"
                + restaurante.getCnpj() + ";"
                + restaurante.getTipoComida() + ";"
                + restaurante.getHorarioFuncionamento() + ";"
                + restaurante.isAberto() + ";"
                + restaurante.getLimitePedidos() + ";"
                + idMotoboy + ";"
                + nomeMotoboy + ";"
                + emailMotoboy + ";"
                + senhaMotoboy + ";"
                + descricaoEnderecoMotoboy + ";"
                + xMotoboy + ";"
                + yMotoboy + ";"
                + cpfMotoboy + ";"
                + disponivelMotoboy + ";"
                + freteMinimoMotoboy + ";"
                + volumeMaximoMotoboy + ";"
                + itensTexto + ";"
                + codigoCupom + ";"
                + tipoCupom + ";"
                + valorCupom + ";"
                + validadeCupom + ";"
                + restauranteCupom + ";"
                + pedido.getSituacao().name() + ";"
                + pedido.getCodigoEntrega() + ";"
                + pedido.getFrete() + ";"
                + pedido.getGorjeta();
    }

    private Pedido converterLinha(String linha) throws DadoInvalidoException {
        String[] partes = linha.split(";", -1);
        if (partes.length < 43) {
            throw new DadoInvalidoException("Linha de pedido invalida.");
        }
        Endereco enderecoCliente = new Endereco(partes[5], Integer.parseInt(partes[6].trim()), Integer.parseInt(partes[7].trim()));
        Cliente cliente = new Cliente(partes[1], partes[2], partes[3], partes[4], enderecoCliente, partes[8], Double.parseDouble(partes[9].trim()));

        Endereco enderecoRestaurante = new Endereco(partes[14], Integer.parseInt(partes[15].trim()), Integer.parseInt(partes[16].trim()));
        Restaurante restaurante = new Restaurante(
                partes[10], partes[11], partes[12], partes[13], enderecoRestaurante,
                partes[17], partes[18], partes[19],
                Boolean.parseBoolean(partes[20].trim()),
                Integer.parseInt(partes[21].trim())
        );

        Motoboy motoboy = null;
        if (!partes[22].trim().isEmpty()) {
            Endereco enderecoMotoboy = new Endereco(
                    partes[26].trim().isEmpty() ? "Endereco motoboy" : partes[26],
                    Integer.parseInt(partes[27].trim()),
                    Integer.parseInt(partes[28].trim())
            );
            motoboy = new Motoboy(
                    partes[22], partes[23], partes[24], partes[25], enderecoMotoboy,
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
                ItemCardapio itemCardapio = new ItemCardapio(
                        campos[0], partes[10], campos[1], campos[2],
                        Double.parseDouble(campos[3].trim()),
                        campos[4],
                        Boolean.parseBoolean(campos[5].trim()),
                        Boolean.parseBoolean(campos[6].trim())
                );
                itens.add(new ItemPedido(itemCardapio, Integer.parseInt(campos[7].trim())));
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
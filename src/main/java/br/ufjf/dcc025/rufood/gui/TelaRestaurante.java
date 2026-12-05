/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.gui;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.enums.TipoDesconto;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Cupom;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.ItemCardapio;
import br.ufjf.dcc025.rufood.modelo.ItemPedido;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.servico.AvaliacaoServico;
import br.ufjf.dcc025.rufood.servico.CardapioServico;
import br.ufjf.dcc025.rufood.servico.CupomServico;
import br.ufjf.dcc025.rufood.servico.PedidoRestauranteServico;
import br.ufjf.dcc025.rufood.servico.RestauranteServico;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class TelaRestaurante extends JFrame {
    private Restaurante restaurante;
    private final RestauranteServico restauranteServico;
    private final CardapioServico cardapioServico;
    private final CupomServico cupomServico;
    private final PedidoRestauranteServico pedidoRestauranteServico;
    private final AvaliacaoServico avaliacaoServico;

    private JLabel labelCabecalho;

    private DefaultTableModel modeloTabelaPedidos;
    private JTable tabelaPedidos;
    private JComboBox<SituacaoPedido> comboSituacaoPedido;

    private DefaultTableModel modeloTabelaCardapio;
    private JTable tabelaCardapio;
    private JTextField campoNomeItem;
    private JTextField campoDescricaoItem;
    private JTextField campoPrecoItem;
    private JTextField campoSecaoItem;
    private JCheckBox checkDisponivelItem;
    private JCheckBox checkPratoDoDiaItem;

    private DefaultTableModel modeloTabelaCupons;
    private JTable tabelaCupons;
    private JTextField campoCodigoCupom;
    private JComboBox<TipoDesconto> comboTipoDesconto;
    private JTextField campoValorCupom;
    private JTextField campoValidadeCupom;

    private JTextField campoTipoComidaConfig;
    private JTextField campoHorarioConfig;
    private JTextField campoLimitePedidosConfig;
    private JCheckBox checkAbertoConfig;

    private JTextField campoNomeConta;
    private JTextField campoEmailConta;
    private JPasswordField campoSenhaConta;
    private JTextField campoCnpjConta;
    private JTextField campoEnderecoDescricaoConta;
    private JTextField campoEnderecoXConta;
    private JTextField campoEnderecoYConta;

    public TelaRestaurante(Restaurante restaurante) throws DadoInvalidoException {
        if (restaurante == null) {
            throw new DadoInvalidoException("Restaurante invalido para abrir a tela.");
        }
        this.restaurante = restaurante;
        this.restauranteServico = new RestauranteServico();
        this.cardapioServico = new CardapioServico();
        this.cupomServico = new CupomServico();
        this.pedidoRestauranteServico = new PedidoRestauranteServico();
        this.avaliacaoServico = new AvaliacaoServico();

        setTitle("RUFood - Painel do Restaurante");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inicializarComponentes();
        carregarDados();
    }

    private void inicializarComponentes() {
        JPanel painelTopo = new JPanel(new BorderLayout());
        labelCabecalho = new JLabel();
        painelTopo.add(labelCabecalho, BorderLayout.CENTER);
        add(painelTopo, BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Pedidos Recebidos", criarAbaPedidos());
        abas.addTab("Cardapio", criarAbaCardapio());
        abas.addTab("Cupons", criarAbaCupons());
        abas.addTab("Funcionamento", criarAbaFuncionamento());
        abas.addTab("Dados do Restaurante", criarAbaDadosRestaurante());

        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarAbaPedidos() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloTabelaPedidos = new DefaultTableModel(
                new Object[]{"ID Pedido", "Cliente", "Itens", "Situacao", "Motoboy", "Frete", "Total"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaPedidos = new JTable(modeloTabelaPedidos);
        painel.add(new JScrollPane(tabelaPedidos), BorderLayout.CENTER);

        JPanel painelAcoes = new JPanel(new GridLayout(1, 5));
        JButton botaoAceitar = new JButton("Aceitar Pedido");
        JButton botaoRecusar = new JButton("Recusar Pedido");
        comboSituacaoPedido = new JComboBox<>(SituacaoPedido.values());
        JButton botaoAlterarSituacao = new JButton("Alterar Situacao");
        JButton botaoAtualizarPedidos = new JButton("Atualizar Lista");

        botaoAceitar.addActionListener(e -> aceitarPedidoSelecionado());
        botaoRecusar.addActionListener(e -> recusarPedidoSelecionado());
        botaoAlterarSituacao.addActionListener(e -> alterarSituacaoPedidoSelecionado());
        botaoAtualizarPedidos.addActionListener(e -> atualizarTabelaPedidos());

        painelAcoes.add(botaoAceitar);
        painelAcoes.add(botaoRecusar);
        painelAcoes.add(comboSituacaoPedido);
        painelAcoes.add(botaoAlterarSituacao);
        painelAcoes.add(botaoAtualizarPedidos);

        painel.add(painelAcoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaCardapio() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloTabelaCardapio = new DefaultTableModel(
                new Object[]{"ID", "Nome", "Descricao", "Preco", "Secao", "Disponivel", "Prato do Dia"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaCardapio = new JTable(modeloTabelaCardapio);
        tabelaCardapio.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormularioItemSelecionado();
            }
        });
        painel.add(new JScrollPane(tabelaCardapio), BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new BorderLayout());

        JPanel painelCampos = new JPanel(new GridLayout(3, 4));
        campoNomeItem = new JTextField();
        campoDescricaoItem = new JTextField();
        campoPrecoItem = new JTextField();
        campoSecaoItem = new JTextField();
        checkDisponivelItem = new JCheckBox("Disponivel para compra", true);
        checkPratoDoDiaItem = new JCheckBox("Prato do dia", false);

        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(campoNomeItem);
        painelCampos.add(new JLabel("Descricao:"));
        painelCampos.add(campoDescricaoItem);
        painelCampos.add(new JLabel("Preco:"));
        painelCampos.add(campoPrecoItem);
        painelCampos.add(new JLabel("Secao:"));
        painelCampos.add(campoSecaoItem);
        painelCampos.add(checkDisponivelItem);
        painelCampos.add(checkPratoDoDiaItem);
        painelCampos.add(new JLabel(""));
        painelCampos.add(new JLabel(""));

        JPanel painelBotoes = new JPanel(new GridLayout(1, 5));
        JButton botaoCadastrarItem = new JButton("Cadastrar Item");
        JButton botaoEditarItem = new JButton("Editar Item");
        JButton botaoRemoverItem = new JButton("Remover Item");
        JButton botaoAlternarDisp = new JButton("Alternar Disponibilidade");
        JButton botaoAlternarDestaque = new JButton("Alternar Prato do Dia");

        botaoCadastrarItem.addActionListener(e -> cadastrarItemCardapio());
        botaoEditarItem.addActionListener(e -> editarItemCardapio());
        botaoRemoverItem.addActionListener(e -> removerItemCardapio());
        botaoAlternarDisp.addActionListener(e -> alternarDisponibilidadeItem());
        botaoAlternarDestaque.addActionListener(e -> alternarPratoDoDiaItem());

        painelBotoes.add(botaoCadastrarItem);
        painelBotoes.add(botaoEditarItem);
        painelBotoes.add(botaoRemoverItem);
        painelBotoes.add(botaoAlternarDisp);
        painelBotoes.add(botaoAlternarDestaque);

        painelInferior.add(painelCampos, BorderLayout.CENTER);
        painelInferior.add(painelBotoes, BorderLayout.SOUTH);
        painel.add(painelInferior, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarAbaCupons() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloTabelaCupons = new DefaultTableModel(
                new Object[]{"Codigo", "Tipo", "Valor", "Validade"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaCupons = new JTable(modeloTabelaCupons);
        painel.add(new JScrollPane(tabelaCupons), BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(2, 4));
        campoCodigoCupom = new JTextField();
        comboTipoDesconto = new JComboBox<>(TipoDesconto.values());
        campoValorCupom = new JTextField();
        campoValidadeCupom = new JTextField();

        painelCampos.add(new JLabel("Codigo:"));
        painelCampos.add(campoCodigoCupom);
        painelCampos.add(new JLabel("Tipo:"));
        painelCampos.add(comboTipoDesconto);
        painelCampos.add(new JLabel("Valor:"));
        painelCampos.add(campoValorCupom);
        painelCampos.add(new JLabel("Validade (AAAA-MM-DD):"));
        painelCampos.add(campoValidadeCupom);

        JButton botaoCriarCupom = new JButton("Criar Cupom");
        botaoCriarCupom.addActionListener(e -> criarCupom());

        painelInferior.add(painelCampos, BorderLayout.CENTER);
        painelInferior.add(botaoCriarCupom, BorderLayout.SOUTH);
        painel.add(painelInferior, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarAbaFuncionamento() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(4, 2));

        campoTipoComidaConfig = new JTextField();
        campoHorarioConfig = new JTextField();
        campoLimitePedidosConfig = new JTextField();
        checkAbertoConfig = new JCheckBox("Restaurante Aberto");

        painelCampos.add(new JLabel("Tipo de Comida:"));
        painelCampos.add(campoTipoComidaConfig);
        painelCampos.add(new JLabel("Horario de Funcionamento:"));
        painelCampos.add(campoHorarioConfig);
        painelCampos.add(new JLabel("Limite de Pedidos em Andamento:"));
        painelCampos.add(campoLimitePedidosConfig);
        painelCampos.add(new JLabel("Status:"));
        painelCampos.add(checkAbertoConfig);

        JButton botaoSalvarConfig = new JButton("Salvar Configuracoes");
        botaoSalvarConfig.addActionListener(e -> salvarConfiguracoesFuncionamento());

        painel.add(painelCampos, BorderLayout.NORTH);
        painel.add(botaoSalvarConfig, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaDadosRestaurante() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(7, 2));

        campoNomeConta = new JTextField();
        campoEmailConta = new JTextField();
        campoSenhaConta = new JPasswordField();
        campoCnpjConta = new JTextField();
        campoEnderecoDescricaoConta = new JTextField();
        campoEnderecoXConta = new JTextField();
        campoEnderecoYConta = new JTextField();

        painelCampos.add(new JLabel("Nome do Restaurante:"));
        painelCampos.add(campoNomeConta);
        painelCampos.add(new JLabel("E-mail:"));
        painelCampos.add(campoEmailConta);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(campoSenhaConta);
        painelCampos.add(new JLabel("CNPJ:"));
        painelCampos.add(campoCnpjConta);
        painelCampos.add(new JLabel("Endereco (Descricao):"));
        painelCampos.add(campoEnderecoDescricaoConta);
        painelCampos.add(new JLabel("Coordenada X (km):"));
        painelCampos.add(campoEnderecoXConta);
        painelCampos.add(new JLabel("Coordenada Y (km):"));
        painelCampos.add(campoEnderecoYConta);

        JPanel painelBotoes = new JPanel(new GridLayout(1, 2));
        JButton botaoEditarConta = new JButton("Salvar Dados do Restaurante");
        JButton botaoRemoverConta = new JButton("Remover Conta do Restaurante");

        botaoEditarConta.addActionListener(e -> salvarDadosRestaurante());
        botaoRemoverConta.addActionListener(e -> removerContaRestaurante());

        painelBotoes.add(botaoEditarConta);
        painelBotoes.add(botaoRemoverConta);

        painel.add(painelCampos, BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        return painel;
    }

    private void carregarDados() {
        atualizarCabecalho();
        atualizarTabelaPedidos();
        atualizarTabelaCardapio();
        atualizarTabelaCupons();
        preencherCamposFuncionamentoEConta();
    }

    private void atualizarCabecalho() {
        try {
            Restaurante atualizado = restauranteServico.buscarPorId(restaurante.getId());
            avaliacaoServico.carregarAvaliacoes(atualizado, atualizado.getId());
            this.restaurante = atualizado;
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
        int emAndamento = 0;
        try {
            emAndamento = restauranteServico.contarPedidosEmAndamento(restaurante.getId());
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        String status = restaurante.isAberto() ? "ABERTO" : "FECHADO";
        String media = String.format("%.1f", restaurante.getMediaAvaliacoes());
        labelCabecalho.setText("Restaurante: " + restaurante.getNome()
                + " | Avaliacao: " + media + " estrelas"
                + " | Status: " + status
                + " | Pedidos em andamento: " + emAndamento + "/" + restaurante.getLimitePedidos());
    }

    private void atualizarTabelaPedidos() {
        modeloTabelaPedidos.setRowCount(0);
        try {
            List<Pedido> pedidos = pedidoRestauranteServico.listarPedidosRecebidos(restaurante.getId());
            for (Pedido pedido : pedidos) {
                String nomeCliente = (pedido.getCliente() != null) ? pedido.getCliente().getNome() : "";
                String nomeMotoboy = (pedido.getMotoboy() != null) ? pedido.getMotoboy().getNome() : "Sem motoboy";
                String resumoItens = formatarResumoItens(pedido.getItens());
                double total = pedidoRestauranteServico.calcularValorTotalPedido(pedido);
                modeloTabelaPedidos.addRow(new Object[]{
                    pedido.getId(),
                    nomeCliente,
                    resumoItens,
                    pedido.getSituacao(),
                    nomeMotoboy,
                    String.format("R$ %.2f", pedido.getFrete()),
                    String.format("R$ %.2f", total)
                });
            }
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatarResumoItens(List<ItemPedido> itens) {
        if (itens == null || itens.isEmpty()) {
            return "";
        }
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < itens.size(); i++) {
            if (i > 0) {
                texto.append(", ");
            }
            texto.append(itens.get(i).toString());
        }
        return texto.toString();
    }

    private void aceitarPedidoSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idPedido = String.valueOf(modeloTabelaPedidos.getValueAt(linha, 0));
        try {
            pedidoRestauranteServico.aceitarPedido(idPedido);
            atualizarTabelaPedidos();
            atualizarCabecalho();
            JOptionPane.showMessageDialog(this, "Pedido aceito e movido para EM_PREPARO.");
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recusarPedidoSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idPedido = String.valueOf(modeloTabelaPedidos.getValueAt(linha, 0));
        try {
            pedidoRestauranteServico.recusarPedido(idPedido);
            atualizarTabelaPedidos();
            atualizarCabecalho();
            JOptionPane.showMessageDialog(this, "Pedido recusado e valor estornado ao cliente.");
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alterarSituacaoPedidoSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idPedido = String.valueOf(modeloTabelaPedidos.getValueAt(linha, 0));
        SituacaoPedido novaSituacao = (SituacaoPedido) comboSituacaoPedido.getSelectedItem();
        try {
            pedidoRestauranteServico.alterarSituacao(idPedido, novaSituacao);
            atualizarTabelaPedidos();
            atualizarCabecalho();
            JOptionPane.showMessageDialog(this, "Situacao do pedido atualizada.");
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabelaCardapio() {
        modeloTabelaCardapio.setRowCount(0);
        try {
            List<ItemCardapio> itens = cardapioServico.listarItens(restaurante.getId());
            for (ItemCardapio item : itens) {
                modeloTabelaCardapio.addRow(new Object[]{
                    item.getId(),
                    item.getNome(),
                    item.getDescricao(),
                    String.format("%.2f", item.getPreco()),
                    item.getSecao(),
                    item.isDisponivel() ? "Sim" : "Nao",
                    item.isPratoDoDia() ? "Sim" : "Nao"
                });
            }
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void preencherFormularioItemSelecionado() {
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            return;
        }
        campoNomeItem.setText(String.valueOf(modeloTabelaCardapio.getValueAt(linha, 1)));
        campoDescricaoItem.setText(String.valueOf(modeloTabelaCardapio.getValueAt(linha, 2)));
        campoPrecoItem.setText(String.valueOf(modeloTabelaCardapio.getValueAt(linha, 3)).replace(",", "."));
        campoSecaoItem.setText(String.valueOf(modeloTabelaCardapio.getValueAt(linha, 4)));
        checkDisponivelItem.setSelected("Sim".equals(modeloTabelaCardapio.getValueAt(linha, 5)));
        checkPratoDoDiaItem.setSelected("Sim".equals(modeloTabelaCardapio.getValueAt(linha, 6)));
    }

    private void cadastrarItemCardapio() {
        try {
            double preco = Double.parseDouble(campoPrecoItem.getText().trim().replace(",", "."));
            cardapioServico.cadastrarItem(
                    restaurante.getId(),
                    campoNomeItem.getText(),
                    campoDescricaoItem.getText(),
                    preco,
                    campoSecaoItem.getText(),
                    checkDisponivelItem.isSelected(),
                    checkPratoDoDiaItem.isSelected()
            );
            limparFormularioItem();
            atualizarTabelaCardapio();
            JOptionPane.showMessageDialog(this, "Item cadastrado no cardapio.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um preco numerico valido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarItemCardapio() {
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idItem = String.valueOf(modeloTabelaCardapio.getValueAt(linha, 0));
        try {
            double preco = Double.parseDouble(campoPrecoItem.getText().trim().replace(",", "."));
            cardapioServico.editarItem(
                    restaurante.getId(),
                    idItem,
                    campoNomeItem.getText(),
                    campoDescricaoItem.getText(),
                    preco,
                    campoSecaoItem.getText(),
                    checkDisponivelItem.isSelected(),
                    checkPratoDoDiaItem.isSelected()
            );
            atualizarTabelaCardapio();
            JOptionPane.showMessageDialog(this, "Item atualizado com sucesso.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um preco numerico valido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerItemCardapio() {
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idItem = String.valueOf(modeloTabelaCardapio.getValueAt(linha, 0));
        try {
            cardapioServico.removerItem(restaurante.getId(), idItem);
            limparFormularioItem();
            atualizarTabelaCardapio();
            JOptionPane.showMessageDialog(this, "Item removido do cardapio.");
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alternarDisponibilidadeItem() {
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idItem = String.valueOf(modeloTabelaCardapio.getValueAt(linha, 0));
        boolean atual = "Sim".equals(modeloTabelaCardapio.getValueAt(linha, 5));
        try {
            cardapioServico.alterarDisponibilidade(restaurante.getId(), idItem, !atual);
            atualizarTabelaCardapio();
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alternarPratoDoDiaItem() {
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idItem = String.valueOf(modeloTabelaCardapio.getValueAt(linha, 0));
        boolean atual = "Sim".equals(modeloTabelaCardapio.getValueAt(linha, 6));
        try {
            cardapioServico.marcarPratoDoDia(restaurante.getId(), idItem, !atual);
            atualizarTabelaCardapio();
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparFormularioItem() {
        campoNomeItem.setText("");
        campoDescricaoItem.setText("");
        campoPrecoItem.setText("");
        campoSecaoItem.setText("");
        checkDisponivelItem.setSelected(true);
        checkPratoDoDiaItem.setSelected(false);
    }

    private void atualizarTabelaCupons() {
        modeloTabelaCupons.setRowCount(0);
        try {
            List<Cupom> cupons = cupomServico.listarCuponsPorRestaurante(restaurante.getId());
            for (Cupom cupom : cupons) {
                modeloTabelaCupons.addRow(new Object[]{
                    cupom.getCodigo(),
                    cupom.getTipo(),
                    cupom.getValor(),
                    cupom.getValidade()
                });
            }
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void criarCupom() {
        try {
            double valor = Double.parseDouble(campoValorCupom.getText().trim().replace(",", "."));
            LocalDate validade = LocalDate.parse(campoValidadeCupom.getText().trim());
            TipoDesconto tipo = (TipoDesconto) comboTipoDesconto.getSelectedItem();
            cupomServico.criarCupom(
                    campoCodigoCupom.getText(),
                    tipo,
                    valor,
                    validade,
                    restaurante.getId()
            );
            campoCodigoCupom.setText("");
            campoValorCupom.setText("");
            campoValidadeCupom.setText("");
            atualizarTabelaCupons();
            JOptionPane.showMessageDialog(this, "Cupom criado com sucesso.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um valor numerico valido para o cupom.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Informe a validade no formato AAAA-MM-DD.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void preencherCamposFuncionamentoEConta() {
        campoTipoComidaConfig.setText(restaurante.getTipoComida());
        campoHorarioConfig.setText(restaurante.getHorarioFuncionamento());
        campoLimitePedidosConfig.setText(String.valueOf(restaurante.getLimitePedidos()));
        checkAbertoConfig.setSelected(restaurante.isAberto());

        campoNomeConta.setText(restaurante.getNome());
        campoEmailConta.setText(restaurante.getEmail());
        campoSenhaConta.setText(restaurante.getSenha());
        campoCnpjConta.setText(restaurante.getCnpj());
        if (restaurante.getEndereco() != null) {
            campoEnderecoDescricaoConta.setText(restaurante.getEndereco().getDescricao());
            campoEnderecoXConta.setText(String.valueOf(restaurante.getEndereco().getX()));
            campoEnderecoYConta.setText(String.valueOf(restaurante.getEndereco().getY()));
        }
    }

    private void salvarConfiguracoesFuncionamento() {
        try {
            int limite = Integer.parseInt(campoLimitePedidosConfig.getText().trim());
            restauranteServico.configurarFuncionamento(
                    restaurante.getId(),
                    campoTipoComidaConfig.getText(),
                    campoHorarioConfig.getText(),
                    checkAbertoConfig.isSelected(),
                    limite
            );
            atualizarCabecalho();
            JOptionPane.showMessageDialog(this, "Configuracoes de funcionamento atualizadas.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um limite de pedidos inteiro valido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarDadosRestaurante() {
        try {
            int x = Integer.parseInt(campoEnderecoXConta.getText().trim());
            int y = Integer.parseInt(campoEnderecoYConta.getText().trim());
            Endereco endereco = new Endereco(campoEnderecoDescricaoConta.getText(), x, y);
            restauranteServico.editarRestaurante(
                    restaurante.getId(),
                    campoNomeConta.getText(),
                    campoEmailConta.getText(),
                    new String(campoSenhaConta.getPassword()),
                    endereco,
                    campoCnpjConta.getText(),
                    restaurante.getTipoComida(),
                    restaurante.getHorarioFuncionamento(),
                    restaurante.isAberto(),
                    restaurante.getLimitePedidos()
            );
            atualizarCabecalho();
            JOptionPane.showMessageDialog(this, "Dados do restaurante atualizados.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe coordenadas inteiras validas para o endereco.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerContaRestaurante() {
        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente remover a conta deste restaurante?",
                "Confirmacao",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            restauranteServico.removerRestaurante(restaurante.getId());
            JOptionPane.showMessageDialog(this, "Conta do restaurante removida.");
            dispose();
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
/* Autor - Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.gui;

import br.ufjf.dcc025.rufood.enums.SituacaoPedido;
import br.ufjf.dcc025.rufood.excecao.CodigoEntregaInvalidoException;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.servico.EntregaServico;
import br.ufjf.dcc025.rufood.servico.FreteServico;
import br.ufjf.dcc025.rufood.servico.MotoboyServico;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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

/**
 * Painel do motoboy: entregas, pedidos disponíveis, preferências,
 * extrato e dados da conta.
 */
public class TelaMotoboy extends JFrame {
    private Motoboy motoboy;
    private final MotoboyServico motoboyServico;
    private final EntregaServico entregaServico;
    private final FreteServico freteServico;

    private JLabel labelCabecalho;

    private DefaultTableModel modeloTabelaEntregas;
    private JTable tabelaEntregas;

    private DefaultTableModel modeloTabelaDisponiveis;
    private JTable tabelaDisponiveis;
    private JLabel labelAvisoDisponiveis;

    private JCheckBox checkDisponivel;
    private JTextField campoFreteMinimo;
    private JTextField campoVolumeMaximo;

    private DefaultTableModel modeloTabelaExtrato;
    private JLabel labelTotalGanho;

    private JTextField campoNomeConta;
    private JTextField campoEmailConta;
    private JPasswordField campoSenhaConta;
    private JTextField campoCpfConta;
    private JTextField campoEnderecoDescricaoConta;
    private JTextField campoEnderecoXConta;
    private JTextField campoEnderecoYConta;

    public TelaMotoboy(Motoboy motoboy) throws DadoInvalidoException {
        if (motoboy == null) {
            throw new DadoInvalidoException("Motoboy invalido para abrir a tela.");
        }
        this.motoboy = motoboy;
        this.motoboyServico = new MotoboyServico();
        this.entregaServico = new EntregaServico();
        this.freteServico = new FreteServico();

        setTitle("RUFood - Painel do Motoboy");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inicializarComponentes();
        carregarDados();
    }

    private void inicializarComponentes() {
        labelCabecalho = new JLabel();
        add(labelCabecalho, BorderLayout.NORTH);

        // A primeira aba adicionada é a que abre
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Minhas Entregas", criarAbaEntregas());
        abas.addTab("Pedidos Disponiveis", criarAbaDisponiveis());
        abas.addTab("Preferencias", criarAbaPreferencias());
        abas.addTab("Extrato", criarAbaExtrato());
        abas.addTab("Minha Conta", criarAbaConta());
        add(abas, BorderLayout.CENTER);
    }

    // Cria um modelo de tabela somente para leitura
    private DefaultTableModel criarModelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel criarAbaEntregas() {
        JPanel painel = new JPanel(new BorderLayout());
        modeloTabelaEntregas = criarModelo("ID Pedido", "Cliente", "Retirada", "Entrega", "Situacao", "Frete");
        tabelaEntregas = new JTable(modeloTabelaEntregas);
        painel.add(new JScrollPane(tabelaEntregas), BorderLayout.CENTER);

        JPanel painelAcoes = new JPanel(new GridLayout(1, 2));
        JButton botaoFinalizar = new JButton("Finalizar Entrega");
        JButton botaoAtualizar = new JButton("Atualizar Lista");
        botaoFinalizar.addActionListener(e -> finalizarEntregaSelecionada());
        botaoAtualizar.addActionListener(e -> atualizarListas());
        painelAcoes.add(botaoFinalizar);
        painelAcoes.add(botaoAtualizar);

        painel.add(painelAcoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaDisponiveis() {
        JPanel painel = new JPanel(new BorderLayout());
        labelAvisoDisponiveis = new JLabel();
        painel.add(labelAvisoDisponiveis, BorderLayout.NORTH);

        modeloTabelaDisponiveis = criarModelo("ID Pedido", "Retirada", "Entrega", "Distancia", "Frete", "Volume");
        tabelaDisponiveis = new JTable(modeloTabelaDisponiveis);
        painel.add(new JScrollPane(tabelaDisponiveis), BorderLayout.CENTER);

        JPanel painelAcoes = new JPanel(new GridLayout(1, 2));
        JButton botaoAssumir = new JButton("Assumir Pedido");
        JButton botaoAtualizar = new JButton("Atualizar Lista");
        botaoAssumir.addActionListener(e -> assumirPedidoSelecionado());
        botaoAtualizar.addActionListener(e -> atualizarListas());
        painelAcoes.add(botaoAssumir);
        painelAcoes.add(botaoAtualizar);

        painel.add(painelAcoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaPreferencias() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(3, 2));
        checkDisponivel = new JCheckBox("Disponivel para entregas");
        campoFreteMinimo = new JTextField();
        campoVolumeMaximo = new JTextField();

        painelCampos.add(new JLabel("Status:"));
        painelCampos.add(checkDisponivel);
        painelCampos.add(new JLabel("Frete Minimo (R$):"));
        painelCampos.add(campoFreteMinimo);
        painelCampos.add(new JLabel("Volume Maximo (itens):"));
        painelCampos.add(campoVolumeMaximo);

        JButton botaoSalvar = new JButton("Salvar Preferencias");
        botaoSalvar.addActionListener(e -> salvarPreferencias());

        painel.add(painelCampos, BorderLayout.NORTH);
        painel.add(botaoSalvar, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaExtrato() {
        JPanel painel = new JPanel(new BorderLayout());
        modeloTabelaExtrato = criarModelo("ID Pedido", "Cliente", "Frete", "Gorjeta", "Total");
        painel.add(new JScrollPane(new JTable(modeloTabelaExtrato)), BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new GridLayout(1, 2));
        labelTotalGanho = new JLabel();
        JButton botaoAtualizar = new JButton("Atualizar Extrato");
        botaoAtualizar.addActionListener(e -> atualizarListas());
        painelInferior.add(labelTotalGanho);
        painelInferior.add(botaoAtualizar);

        painel.add(painelInferior, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaConta() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(7, 2));
        campoNomeConta = new JTextField();
        campoEmailConta = new JTextField();
        campoSenhaConta = new JPasswordField();
        campoCpfConta = new JTextField();
        campoEnderecoDescricaoConta = new JTextField();
        campoEnderecoXConta = new JTextField();
        campoEnderecoYConta = new JTextField();

        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(campoNomeConta);
        painelCampos.add(new JLabel("E-mail:"));
        painelCampos.add(campoEmailConta);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(campoSenhaConta);
        painelCampos.add(new JLabel("CPF:"));
        painelCampos.add(campoCpfConta);
        painelCampos.add(new JLabel("Endereco (Descricao):"));
        painelCampos.add(campoEnderecoDescricaoConta);
        painelCampos.add(new JLabel("Coordenada X (km):"));
        painelCampos.add(campoEnderecoXConta);
        painelCampos.add(new JLabel("Coordenada Y (km):"));
        painelCampos.add(campoEnderecoYConta);

        JPanel painelBotoes = new JPanel(new GridLayout(1, 2));
        JButton botaoEditar = new JButton("Salvar Meus Dados");
        JButton botaoRemover = new JButton("Remover Minha Conta");
        botaoEditar.addActionListener(e -> salvarDadosConta());
        botaoRemover.addActionListener(e -> removerConta());
        painelBotoes.add(botaoEditar);
        painelBotoes.add(botaoRemover);

        painel.add(painelCampos, BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        return painel;
    }

    private void carregarDados() {
        atualizarListas();
        preencherCampos();
    }

    // Relê os arquivos sem apagar o que está sendo digitado nos formulários
    private void atualizarListas() {
        atualizarCabecalho();
        atualizarTabelaEntregas();
        atualizarTabelaDisponiveis();
        atualizarExtrato();
    }

    private void atualizarCabecalho() {
        try {
            motoboy = motoboyServico.buscarPorId(motoboy.getId());
        } catch (DadoInvalidoException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
        String status = motoboy.isDisponivel() ? "DISPONIVEL" : "INDISPONIVEL";
        labelCabecalho.setText("Motoboy: " + motoboy.getNome() + " | Status: " + status);
    }

    private void atualizarTabelaEntregas() {
        modeloTabelaEntregas.setRowCount(0);
        try {
            for (Pedido pedido : entregaServico.listarMeusPedidos(motoboy.getId())) {
                modeloTabelaEntregas.addRow(new Object[]{
                        pedido.getId(),
                        pedido.getCliente().getNome(),
                        pedido.getRestaurante().getEndereco(),
                        pedido.getCliente().getEndereco(),
                        pedido.getSituacao(),
                        formatarValor(pedido.getFrete())
                });
            }
        } catch (DadoInvalidoException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void atualizarTabelaDisponiveis() {
        modeloTabelaDisponiveis.setRowCount(0);
        // Indisponível não é erro: apenas avisa na própria aba
        if (!motoboy.isDisponivel()) {
            labelAvisoDisponiveis.setText("Voce esta indisponivel. Altere em Preferencias para ver pedidos.");
            return;
        }
        labelAvisoDisponiveis.setText("Pedidos compativeis com as suas preferencias:");
        try {
            for (Pedido pedido : entregaServico.listarPedidosDisponiveis(motoboy.getId())) {
                Endereco retirada = pedido.getRestaurante().getEndereco();
                Endereco entrega = pedido.getCliente().getEndereco();
                modeloTabelaDisponiveis.addRow(new Object[]{
                        pedido.getId(),
                        retirada,
                        entrega,
                        freteServico.calcularDistancia(retirada, entrega) + " km",
                        formatarValor(pedido.getFrete()),
                        freteServico.calcularVolume(pedido)
                });
            }
        } catch (DadoInvalidoException | PersistenciaException | SituacaoInvalidaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void atualizarExtrato() {
        modeloTabelaExtrato.setRowCount(0);
        labelTotalGanho.setText("Total ganho: " + formatarValor(0));
        try {
            List<Pedido> entregas = entregaServico.listarExtrato(motoboy.getId());
            for (Pedido pedido : entregas) {
                modeloTabelaExtrato.addRow(new Object[]{
                        pedido.getId(),
                        pedido.getCliente().getNome(),
                        formatarValor(pedido.getFrete()),
                        formatarValor(pedido.getGorjeta()),
                        formatarValor(pedido.getFrete() + pedido.getGorjeta())
                });
            }
            labelTotalGanho.setText("Total ganho: " + formatarValor(entregaServico.calcularTotalGanho(entregas)));
        } catch (DadoInvalidoException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void preencherCampos() {
        checkDisponivel.setSelected(motoboy.isDisponivel());
        campoFreteMinimo.setText(String.valueOf(motoboy.getFreteMinimo()));
        campoVolumeMaximo.setText(String.valueOf(motoboy.getVolumeMaximo()));

        campoNomeConta.setText(motoboy.getNome());
        campoEmailConta.setText(motoboy.getEmail());
        campoSenhaConta.setText(motoboy.getSenha());
        campoCpfConta.setText(motoboy.getCpf());
        campoEnderecoDescricaoConta.setText(motoboy.getEndereco().getDescricao());
        campoEnderecoXConta.setText(String.valueOf(motoboy.getEndereco().getX()));
        campoEnderecoYConta.setText(String.valueOf(motoboy.getEndereco().getY()));
    }

    private void assumirPedidoSelecionado() {
        int linha = tabelaDisponiveis.getSelectedRow();
        if (linha < 0) {
            mostrarAviso("Selecione um pedido na tabela.");
            return;
        }
        String idPedido = String.valueOf(modeloTabelaDisponiveis.getValueAt(linha, 0));
        try {
            entregaServico.assumirPedido(motoboy.getId(), idPedido);
            JOptionPane.showMessageDialog(this, "Pedido assumido. Aguarde a saida pelo restaurante.");
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
        // Atualiza também após erro, pois a lista pode estar desatualizada
        atualizarListas();
    }

    private void finalizarEntregaSelecionada() {
        int linha = tabelaEntregas.getSelectedRow();
        if (linha < 0) {
            mostrarAviso("Selecione uma entrega na tabela.");
            return;
        }
        String idPedido = String.valueOf(modeloTabelaEntregas.getValueAt(linha, 0));
        SituacaoPedido situacao = (SituacaoPedido) modeloTabelaEntregas.getValueAt(linha, 4);
        // Evita pedir o código de um pedido que ainda não saiu ou já foi entregue
        if (situacao != SituacaoPedido.EM_ENTREGA) {
            mostrarAviso("Somente pedidos em entrega podem ser finalizados.");
            return;
        }
        String codigo = JOptionPane.showInputDialog(this, "Informe o codigo fornecido pelo cliente:");
        if (codigo == null) {
            return;
        }
        try {
            entregaServico.finalizarEntrega(motoboy.getId(), idPedido, codigo);
            atualizarListas();
            JOptionPane.showMessageDialog(this, "Entrega finalizada com sucesso.");
        } catch (CodigoEntregaInvalidoException | DadoInvalidoException
                 | SituacaoInvalidaException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void salvarPreferencias() {
        try {
            double freteMinimo = Double.parseDouble(campoFreteMinimo.getText().trim().replace(",", "."));
            int volumeMaximo = Integer.parseInt(campoVolumeMaximo.getText().trim());
            motoboyServico.configurarPreferencias(
                    motoboy.getId(), checkDisponivel.isSelected(), freteMinimo, volumeMaximo);
            atualizarListas();
            JOptionPane.showMessageDialog(this, "Preferencias atualizadas.");
        } catch (NumberFormatException e) {
            mostrarErro("Informe frete minimo e volume maximo validos.");
        } catch (DadoInvalidoException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void salvarDadosConta() {
        try {
            int x = Integer.parseInt(campoEnderecoXConta.getText().trim());
            int y = Integer.parseInt(campoEnderecoYConta.getText().trim());
            Endereco endereco = new Endereco(campoEnderecoDescricaoConta.getText(), x, y);
            // As preferências são mantidas; elas têm uma aba própria
            motoboyServico.editarMotoboy(
                    motoboy.getId(),
                    campoNomeConta.getText(),
                    campoEmailConta.getText(),
                    new String(campoSenhaConta.getPassword()),
                    endereco,
                    campoCpfConta.getText(),
                    motoboy.isDisponivel(),
                    motoboy.getFreteMinimo(),
                    motoboy.getVolumeMaximo()
            );
            atualizarListas();
            JOptionPane.showMessageDialog(this, "Dados atualizados.");
        } catch (NumberFormatException e) {
            mostrarErro("Informe coordenadas inteiras validas para o endereco.");
        } catch (DadoInvalidoException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void removerConta() {
        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente remover a sua conta?",
                "Confirmacao",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            motoboyServico.removerMotoboy(motoboy.getId());
            JOptionPane.showMessageDialog(this, "Conta removida.");
            dispose();
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            mostrarErro(e.getMessage());
        }
    }

    private String formatarValor(double valor) {
        return String.format("R$ %.2f", valor);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
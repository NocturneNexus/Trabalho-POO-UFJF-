/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.gui;

import br.ufjf.dcc025.rufood.excecao.CupomInvalidoException;
import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.excecao.RestauranteIndisponivelException;
import br.ufjf.dcc025.rufood.excecao.SaldoInsuficienteException;
import br.ufjf.dcc025.rufood.excecao.SituacaoInvalidaException;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.modelo.ItemCardapio;
import br.ufjf.dcc025.rufood.modelo.ItemPedido;
import br.ufjf.dcc025.rufood.modelo.Pedido;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.servico.AvaliacaoServico;
import br.ufjf.dcc025.rufood.servico.CardapioServico;
import br.ufjf.dcc025.rufood.servico.ClienteServico;
import br.ufjf.dcc025.rufood.servico.PedidoClienteServico;
import br.ufjf.dcc025.rufood.servico.UsuarioServico;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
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

public class TelaCliente extends JFrame {
    private static final int ABA_FAZER_PEDIDO = 2;

    private Cliente cliente;
    private final ClienteServico clienteServico;
    private final UsuarioServico usuarioServico;
    private final PedidoClienteServico pedidoClienteServico;
    private final AvaliacaoServico avaliacaoServico;
    private final CardapioServico cardapioServico;

    private final List<Pedido> pedidosExibidos;
    private final List<Restaurante> restaurantesEncontrados;
    private final List<ItemCardapio> itensDoCardapio;
    private final List<ItemPedido> carrinho;
    private Restaurante restauranteEscolhido;

    private JLabel labelCabecalho;
    private JTabbedPane abas;

    private DefaultTableModel modeloTabelaPedidos;
    private JTable tabelaPedidos;

    private JTextField campoBusca;
    private DefaultTableModel modeloTabelaRestaurantes;
    private JTable tabelaRestaurantes;

    private JLabel labelRestauranteEscolhido;
    private DefaultTableModel modeloTabelaCardapio;
    private JTable tabelaCardapio;
    private DefaultTableModel modeloTabelaCarrinho;
    private JTable tabelaCarrinho;
    private JTextField campoQuantidade;
    private JTextField campoCupom;

    private JLabel labelSaldo;
    private JTextField campoValorCredito;

    private JTextField campoNomeConta;
    private JTextField campoEmailConta;
    private JPasswordField campoSenhaConta;
    private JTextField campoEnderecoConta;
    private JTextField campoXConta;
    private JTextField campoYConta;
    private JTextField campoCpfConta;

    public TelaCliente(Cliente cliente) throws DadoInvalidoException {
        if (cliente == null) {
            throw new DadoInvalidoException("Cliente invalido para abrir a tela.");
        }
        this.cliente = cliente;
        this.clienteServico = new ClienteServico();
        this.usuarioServico = new UsuarioServico();
        this.pedidoClienteServico = new PedidoClienteServico();
        this.avaliacaoServico = new AvaliacaoServico();
        this.cardapioServico = new CardapioServico();
        this.pedidosExibidos = new ArrayList<>();
        this.restaurantesEncontrados = new ArrayList<>();
        this.itensDoCardapio = new ArrayList<>();
        this.carrinho = new ArrayList<>();

        setTitle("RUFood - Cliente");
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

        abas = new JTabbedPane();
        abas.addTab("Meus Pedidos", criarAbaPedidos());
        abas.addTab("Restaurantes", criarAbaRestaurantes());
        abas.addTab("Fazer Pedido", criarAbaFazerPedido());
        abas.addTab("Saldo", criarAbaSaldo());
        abas.addTab("Minha Conta", criarAbaConta());
        add(abas, BorderLayout.CENTER);
    }

    private DefaultTableModel criarModeloTabela(Object[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel criarAbaPedidos() {
        JPanel painel = new JPanel(new BorderLayout());
        modeloTabelaPedidos = criarModeloTabela(new Object[]{
            "ID Pedido", "Restaurante", "Motoboy", "Itens", "Situacao", "Codigo de entrega", "Total", "Gorjeta",
            "Aguarda voce"
        });
        tabelaPedidos = new JTable(modeloTabelaPedidos);
        painel.add(new JLabel("Os pedidos que aguardam uma acao sua aparecem primeiro."), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaPedidos), BorderLayout.CENTER);

        JPanel painelAcoes = new JPanel(new GridLayout(1, 4));
        JButton botaoAvaliarRestaurante = new JButton("Avaliar Restaurante");
        JButton botaoAvaliarMotoboy = new JButton("Avaliar Motoboy");
        JButton botaoGorjeta = new JButton("Dar Gorjeta");
        JButton botaoAtualizar = new JButton("Atualizar Lista");
        botaoAvaliarRestaurante.addActionListener(e -> avaliarRestaurante());
        botaoAvaliarMotoboy.addActionListener(e -> avaliarMotoboy());
        botaoGorjeta.addActionListener(e -> darGorjeta());
        botaoAtualizar.addActionListener(e -> {
            atualizarCabecalho();
            atualizarTabelaPedidos();
        });
        painelAcoes.add(botaoAvaliarRestaurante);
        painelAcoes.add(botaoAvaliarMotoboy);
        painelAcoes.add(botaoGorjeta);
        painelAcoes.add(botaoAtualizar);

        painel.add(painelAcoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaRestaurantes() {
        JPanel painel = new JPanel(new BorderLayout());

        JPanel painelBusca = new JPanel(new GridLayout(1, 3));
        campoBusca = new JTextField();
        JButton botaoBuscar = new JButton("Buscar");
        botaoBuscar.addActionListener(e -> buscarRestaurantes());
        painelBusca.add(new JLabel("Nome ou tipo de comida:"));
        painelBusca.add(campoBusca);
        painelBusca.add(botaoBuscar);

        modeloTabelaRestaurantes = criarModeloTabela(new Object[]{
            "Nome", "Tipo de comida", "Horario", "Avaliacao", "Funcionamento"
        });
        tabelaRestaurantes = new JTable(modeloTabelaRestaurantes);

        JButton botaoCardapio = new JButton("Ver cardapio e fazer pedido");
        botaoCardapio.addActionListener(e -> abrirCardapio());

        painel.add(painelBusca, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaRestaurantes), BorderLayout.CENTER);
        painel.add(botaoCardapio, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaFazerPedido() {
        JPanel painel = new JPanel(new BorderLayout());
        labelRestauranteEscolhido = new JLabel("Escolha um restaurante na aba Restaurantes.");
        painel.add(labelRestauranteEscolhido, BorderLayout.NORTH);

        modeloTabelaCardapio = criarModeloTabela(new Object[]{
            "Secao", "Item", "Descricao", "Preco", "Disponivel"
        });
        tabelaCardapio = new JTable(modeloTabelaCardapio);
        modeloTabelaCarrinho = criarModeloTabela(new Object[]{"Item no carrinho", "Quantidade", "Preco unitario"});
        tabelaCarrinho = new JTable(modeloTabelaCarrinho);

        JPanel painelTabelas = new JPanel(new GridLayout(2, 1));
        painelTabelas.add(new JScrollPane(tabelaCardapio));
        painelTabelas.add(new JScrollPane(tabelaCarrinho));
        painel.add(painelTabelas, BorderLayout.CENTER);

        JPanel painelAcoes = new JPanel(new GridLayout(2, 4));
        campoQuantidade = new JTextField("1");
        campoCupom = new JTextField();
        JButton botaoAdicionar = new JButton("Adicionar ao carrinho");
        JButton botaoRemover = new JButton("Remover do carrinho");
        JButton botaoResumo = new JButton("Ver resumo e confirmar");
        JButton botaoLimpar = new JButton("Esvaziar carrinho");
        botaoAdicionar.addActionListener(e -> adicionarAoCarrinho());
        botaoRemover.addActionListener(e -> removerDoCarrinho());
        botaoResumo.addActionListener(e -> confirmarPedido());
        botaoLimpar.addActionListener(e -> {
            carrinho.clear();
            atualizarTabelaCarrinho();
        });
        painelAcoes.add(new JLabel("Quantidade:"));
        painelAcoes.add(campoQuantidade);
        painelAcoes.add(botaoAdicionar);
        painelAcoes.add(botaoRemover);
        painelAcoes.add(new JLabel("Cupom (opcional):"));
        painelAcoes.add(campoCupom);
        painelAcoes.add(botaoResumo);
        painelAcoes.add(botaoLimpar);

        painel.add(painelAcoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaSaldo() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(3, 2));
        labelSaldo = new JLabel();
        campoValorCredito = new JTextField();
        JButton botaoAdicionar = new JButton("Adicionar credito");
        botaoAdicionar.addActionListener(e -> adicionarCredito());

        painelCampos.add(labelSaldo);
        painelCampos.add(new JLabel(""));
        painelCampos.add(new JLabel("Valor da recarga (R$):"));
        painelCampos.add(campoValorCredito);
        painelCampos.add(new JLabel(""));
        painelCampos.add(botaoAdicionar);

        painel.add(painelCampos, BorderLayout.NORTH);
        return painel;
    }

    private JPanel criarAbaConta() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(7, 2));
        campoNomeConta = new JTextField();
        campoEmailConta = new JTextField();
        campoSenhaConta = new JPasswordField();
        campoEnderecoConta = new JTextField();
        campoXConta = new JTextField();
        campoYConta = new JTextField();
        campoCpfConta = new JTextField();

        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(campoNomeConta);
        painelCampos.add(new JLabel("E-mail:"));
        painelCampos.add(campoEmailConta);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(campoSenhaConta);
        painelCampos.add(new JLabel("Endereco:"));
        painelCampos.add(campoEnderecoConta);
        painelCampos.add(new JLabel("Coordenada X (km):"));
        painelCampos.add(campoXConta);
        painelCampos.add(new JLabel("Coordenada Y (km):"));
        painelCampos.add(campoYConta);
        painelCampos.add(new JLabel("CPF:"));
        painelCampos.add(campoCpfConta);

        JPanel painelBotoes = new JPanel(new GridLayout(1, 2));
        JButton botaoSalvar = new JButton("Salvar alteracoes");
        JButton botaoRemover = new JButton("Remover minha conta");
        botaoSalvar.addActionListener(e -> salvarConta());
        botaoRemover.addActionListener(e -> removerConta());
        painelBotoes.add(botaoSalvar);
        painelBotoes.add(botaoRemover);

        painel.add(painelCampos, BorderLayout.NORTH);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        return painel;
    }

    private void carregarDados() {
        atualizarCabecalho();
        atualizarTabelaPedidos();
        buscarRestaurantes();
        preencherCamposConta();
    }

    private void atualizarCabecalho() {
        try {
            cliente = clienteServico.buscarCliente(cliente.getId());
            String saldo = String.format("R$ %.2f", cliente.getSaldo());
            labelCabecalho.setText("Cliente: " + cliente.getNome() + " | Saldo: " + saldo);
            labelSaldo.setText("Saldo atual: " + saldo);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabelaPedidos() {
        modeloTabelaPedidos.setRowCount(0);
        pedidosExibidos.clear();
        try {
            for (Pedido pedido : clienteServico.listarPedidos(cliente.getId())) {
                pedidosExibidos.add(pedido);
                String aguarda = "";
                if (clienteServico.possuiAcaoPendente(pedido)) {
                    aguarda = "Sim";
                }
                modeloTabelaPedidos.addRow(new Object[]{
                    pedido.getId(),
                    descreverComMedia(pedido.getRestaurante().getNome(), pedido.getRestaurante().getMediaAvaliacoes()),
                    descreverMotoboy(pedido),
                    formatarItens(pedido.getItens()),
                    pedido.getSituacao(),
                    pedido.getCodigoEntrega(),
                    String.format("R$ %.2f", pedidoClienteServico.calcularTotal(pedido)),
                    String.format("R$ %.2f", pedido.getGorjeta()),
                    aguarda
                });
            }
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String descreverMotoboy(Pedido pedido) {
        if (pedido.getMotoboy() == null) {
            return "-";
        }
        return descreverComMedia(pedido.getMotoboy().getNome(), pedido.getMotoboy().getMediaAvaliacoes());
    }

    private String descreverComMedia(String nome, double media) {
        return nome + " (" + descreverMedia(media) + ")";
    }

    private String descreverMedia(double media) {
        if (media == 0) {
            return "sem avaliacoes";
        }
        return String.format("%.1f estrelas", media);
    }

    private String formatarItens(List<ItemPedido> itens) {
        StringBuilder texto = new StringBuilder();
        for (ItemPedido itemPedido : itens) {
            if (texto.length() > 0) {
                texto.append(", ");
            }
            texto.append(itemPedido.toString());
        }
        return texto.toString();
    }

    private Pedido pedidoSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return pedidosExibidos.get(linha);
    }

    private Integer escolherEstrelas(String pergunta) {
        Integer[] opcoes = {5, 4, 3, 2, 1};
        return (Integer) JOptionPane.showInputDialog(this, pergunta, "Avaliar", JOptionPane.QUESTION_MESSAGE,
                null, opcoes, opcoes[0]);
    }

    private void avaliarRestaurante() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            return;
        }
        Integer estrelas = escolherEstrelas("Quantas estrelas para " + pedido.getRestaurante().getNome() + "?");
        if (estrelas == null) {
            return;
        }
        try {
            avaliacaoServico.avaliarRestaurante(cliente.getId(), pedido.getId(), estrelas);
            atualizarTabelaPedidos();
            JOptionPane.showMessageDialog(this, "Avaliacao do restaurante registrada.");
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void avaliarMotoboy() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            return;
        }
        Integer estrelas = escolherEstrelas("Quantas estrelas para o motoboy deste pedido?");
        if (estrelas == null) {
            return;
        }
        try {
            avaliacaoServico.avaliarMotoboy(cliente.getId(), pedido.getId(), estrelas);
            atualizarTabelaPedidos();
            JOptionPane.showMessageDialog(this, "Avaliacao do motoboy registrada.");
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void darGorjeta() {
        Pedido pedido = pedidoSelecionado();
        if (pedido == null) {
            return;
        }
        String texto = JOptionPane.showInputDialog(this, "Valor da gorjeta para o motoboy (R$):");
        if (texto == null) {
            return;
        }
        try {
            double valor = Double.parseDouble(texto.trim().replace(",", "."));
            pedidoClienteServico.darGorjeta(cliente.getId(), pedido.getId(), valor);
            atualizarCabecalho();
            atualizarTabelaPedidos();
            JOptionPane.showMessageDialog(this, "Gorjeta enviada ao motoboy.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um valor numerico valido.", "Erro",
                    JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | SituacaoInvalidaException | SaldoInsuficienteException
                | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarRestaurantes() {
        modeloTabelaRestaurantes.setRowCount(0);
        restaurantesEncontrados.clear();
        try {
            for (Restaurante restaurante : clienteServico.buscarRestaurantes(campoBusca.getText())) {
                restaurantesEncontrados.add(restaurante);
                modeloTabelaRestaurantes.addRow(new Object[]{
                    restaurante.getNome(),
                    restaurante.getTipoComida(),
                    restaurante.getHorarioFuncionamento(),
                    descreverMedia(restaurante.getMediaAvaliacoes()),
                    clienteServico.descreverFuncionamento(restaurante)
                });
            }
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirCardapio() {
        int linha = tabelaRestaurantes.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um restaurante na tabela.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Restaurante escolhido = restaurantesEncontrados.get(linha);
        if (restauranteEscolhido == null || !restauranteEscolhido.equals(escolhido)) {
            carrinho.clear();
            atualizarTabelaCarrinho();
        }
        restauranteEscolhido = escolhido;
        labelRestauranteEscolhido.setText("Cardapio de " + escolhido.getNome()
                + " - os pratos do dia aparecem em destaque no topo.");
        atualizarTabelaCardapio();
        abas.setSelectedIndex(ABA_FAZER_PEDIDO);
    }

    private void atualizarTabelaCardapio() {
        modeloTabelaCardapio.setRowCount(0);
        itensDoCardapio.clear();
        try {
            for (ItemCardapio item : cardapioServico.listarPratosDoDia(restauranteEscolhido.getId())) {
                adicionarLinhaCardapio("PRATO DO DIA", item);
            }
            Map<String, List<ItemCardapio>> secoes = cardapioServico.organizarPorSecao(restauranteEscolhido.getId());
            for (Map.Entry<String, List<ItemCardapio>> secao : secoes.entrySet()) {
                for (ItemCardapio item : secao.getValue()) {
                    adicionarLinhaCardapio(secao.getKey(), item);
                }
            }
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarLinhaCardapio(String secao, ItemCardapio item) {
        itensDoCardapio.add(item);
        String disponivel = "Nao";
        if (item.isDisponivel()) {
            disponivel = "Sim";
        }
        modeloTabelaCardapio.addRow(new Object[]{
            secao,
            item.getNome(),
            item.getDescricao(),
            String.format("R$ %.2f", item.getPreco()),
            disponivel
        });
    }

    private void adicionarAoCarrinho() {
        if (restauranteEscolhido == null) {
            JOptionPane.showMessageDialog(this, "Escolha um restaurante na aba Restaurantes.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int linha = tabelaCardapio.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item do cardapio.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int quantidade = Integer.parseInt(campoQuantidade.getText().trim());
            carrinho.add(new ItemPedido(itensDoCardapio.get(linha), quantidade));
            atualizarTabelaCarrinho();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe uma quantidade inteira.", "Erro",
                    JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerDoCarrinho() {
        int linha = tabelaCarrinho.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item do carrinho.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        carrinho.remove(linha);
        atualizarTabelaCarrinho();
    }

    private void atualizarTabelaCarrinho() {
        modeloTabelaCarrinho.setRowCount(0);
        for (ItemPedido itemPedido : carrinho) {
            modeloTabelaCarrinho.addRow(new Object[]{
                itemPedido.getItem().getNome(),
                itemPedido.getQuantidade(),
                String.format("R$ %.2f", itemPedido.getItem().getPreco())
            });
        }
    }

    private void confirmarPedido() {
        if (restauranteEscolhido == null) {
            JOptionPane.showMessageDialog(this, "Escolha um restaurante na aba Restaurantes.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Pedido pedido = pedidoClienteServico.montarPedido(
                    cliente.getId(), restauranteEscolhido.getId(), carrinho, campoCupom.getText());
            String resumo = String.format(
                    "Valor dos itens: R$ %.2f\nDesconto: - R$ %.2f\nFrete: R$ %.2f\nTotal: R$ %.2f\n\n"
                    + "Confirmar o pedido? O total sera debitado do seu saldo.",
                    pedidoClienteServico.calcularValorItens(pedido),
                    pedidoClienteServico.calcularDesconto(pedido),
                    pedido.getFrete(),
                    pedidoClienteServico.calcularTotal(pedido));
            int resposta = JOptionPane.showConfirmDialog(this, resumo, "Resumo do pedido",
                    JOptionPane.YES_NO_OPTION);
            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }
            pedidoClienteServico.confirmarPedido(pedido);
            carrinho.clear();
            campoCupom.setText("");
            atualizarTabelaCarrinho();
            atualizarCabecalho();
            atualizarTabelaPedidos();
            buscarRestaurantes();
            JOptionPane.showMessageDialog(this, "Pedido realizado! O seu codigo de entrega e "
                    + pedido.getCodigoEntrega() + ". Informe-o ao motoboy no recebimento.");
        } catch (DadoInvalidoException | RestauranteIndisponivelException | CupomInvalidoException
                | SaldoInsuficienteException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarCredito() {
        try {
            double valor = Double.parseDouble(campoValorCredito.getText().trim().replace(",", "."));
            clienteServico.adicionarCredito(cliente.getId(), valor);
            campoValorCredito.setText("");
            atualizarCabecalho();
            JOptionPane.showMessageDialog(this, "Credito adicionado ao seu saldo.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um valor numerico valido.", "Erro",
                    JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void preencherCamposConta() {
        campoNomeConta.setText(cliente.getNome());
        campoEmailConta.setText(cliente.getEmail());
        campoSenhaConta.setText(cliente.getSenha());
        campoEnderecoConta.setText(cliente.getEndereco().getDescricao());
        campoXConta.setText(String.valueOf(cliente.getEndereco().getX()));
        campoYConta.setText(String.valueOf(cliente.getEndereco().getY()));
        campoCpfConta.setText(cliente.getCpf());
    }

    private void salvarConta() {
        try {
            int x = Integer.parseInt(campoXConta.getText().trim());
            int y = Integer.parseInt(campoYConta.getText().trim());
            Endereco endereco = new Endereco(campoEnderecoConta.getText(), x, y);
            usuarioServico.editarCliente(
                    cliente.getId(),
                    campoNomeConta.getText(),
                    campoEmailConta.getText(),
                    new String(campoSenhaConta.getPassword()),
                    endereco,
                    campoCpfConta.getText()
            );
            atualizarCabecalho();
            preencherCamposConta();
            JOptionPane.showMessageDialog(this, "Dados atualizados.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "As coordenadas do endereco devem ser numeros inteiros.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerConta() {
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Remover a sua conta? Esta acao nao pode ser desfeita.", "Remover conta",
                JOptionPane.YES_NO_OPTION);
        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            usuarioServico.removerCliente(cliente.getId());
            JOptionPane.showMessageDialog(this, "Conta removida.");
            dispose();
        } catch (DadoInvalidoException | SituacaoInvalidaException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}

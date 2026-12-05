/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.gui;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Endereco;
import br.ufjf.dcc025.rufood.servico.UsuarioServico;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class TelaCadastroUsuario extends JFrame {
    private final UsuarioServico usuarioServico;

    private JTextField campoNomeCliente;
    private JTextField campoEmailCliente;
    private JPasswordField campoSenhaCliente;
    private JTextField campoEnderecoCliente;
    private JTextField campoXCliente;
    private JTextField campoYCliente;
    private JTextField campoCpfCliente;

    private JTextField campoNomeRestaurante;
    private JTextField campoEmailRestaurante;
    private JPasswordField campoSenhaRestaurante;
    private JTextField campoEnderecoRestaurante;
    private JTextField campoXRestaurante;
    private JTextField campoYRestaurante;
    private JTextField campoCnpjRestaurante;
    private JTextField campoTipoComidaRestaurante;
    private JTextField campoHorarioRestaurante;
    private JTextField campoLimiteRestaurante;
    private JCheckBox checkAbertoRestaurante;

    private JTextField campoNomeMotoboy;
    private JTextField campoEmailMotoboy;
    private JPasswordField campoSenhaMotoboy;
    private JTextField campoEnderecoMotoboy;
    private JTextField campoXMotoboy;
    private JTextField campoYMotoboy;
    private JTextField campoCpfMotoboy;
    private JTextField campoFreteMinimoMotoboy;
    private JTextField campoVolumeMaximoMotoboy;
    private JCheckBox checkDisponivelMotoboy;

    public TelaCadastroUsuario() {
        this.usuarioServico = new UsuarioServico();

        setTitle("RUFood - Criar conta");
        setSize(520, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cliente", criarAbaCliente());
        abas.addTab("Restaurante", criarAbaRestaurante());
        abas.addTab("Motoboy", criarAbaMotoboy());
        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarAbaCliente() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(7, 2));
        campoNomeCliente = new JTextField();
        campoEmailCliente = new JTextField();
        campoSenhaCliente = new JPasswordField();
        campoEnderecoCliente = new JTextField();
        campoXCliente = new JTextField();
        campoYCliente = new JTextField();
        campoCpfCliente = new JTextField();

        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(campoNomeCliente);
        painelCampos.add(new JLabel("E-mail:"));
        painelCampos.add(campoEmailCliente);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(campoSenhaCliente);
        painelCampos.add(new JLabel("Endereco:"));
        painelCampos.add(campoEnderecoCliente);
        painelCampos.add(new JLabel("Coordenada X (km):"));
        painelCampos.add(campoXCliente);
        painelCampos.add(new JLabel("Coordenada Y (km):"));
        painelCampos.add(campoYCliente);
        painelCampos.add(new JLabel("CPF:"));
        painelCampos.add(campoCpfCliente);

        JButton botaoCadastrar = new JButton("Criar conta de Cliente");
        botaoCadastrar.addActionListener(e -> cadastrarCliente());

        painel.add(painelCampos, BorderLayout.CENTER);
        painel.add(botaoCadastrar, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaRestaurante() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(12, 2));
        campoNomeRestaurante = new JTextField();
        campoEmailRestaurante = new JTextField();
        campoSenhaRestaurante = new JPasswordField();
        campoEnderecoRestaurante = new JTextField();
        campoXRestaurante = new JTextField();
        campoYRestaurante = new JTextField();
        campoCnpjRestaurante = new JTextField();
        campoTipoComidaRestaurante = new JTextField();
        campoHorarioRestaurante = new JTextField();
        campoLimiteRestaurante = new JTextField();
        checkAbertoRestaurante = new JCheckBox("Aberto para pedidos", true);

        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(campoNomeRestaurante);
        painelCampos.add(new JLabel("E-mail:"));
        painelCampos.add(campoEmailRestaurante);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(campoSenhaRestaurante);
        painelCampos.add(new JLabel("Endereco:"));
        painelCampos.add(campoEnderecoRestaurante);
        painelCampos.add(new JLabel("Coordenada X (km):"));
        painelCampos.add(campoXRestaurante);
        painelCampos.add(new JLabel("Coordenada Y (km):"));
        painelCampos.add(campoYRestaurante);
        painelCampos.add(new JLabel("CNPJ:"));
        painelCampos.add(campoCnpjRestaurante);
        painelCampos.add(new JLabel("Tipo de comida:"));
        painelCampos.add(campoTipoComidaRestaurante);
        painelCampos.add(new JLabel("Horario de funcionamento:"));
        painelCampos.add(campoHorarioRestaurante);
        painelCampos.add(new JLabel("Limite de pedidos em andamento:"));
        painelCampos.add(campoLimiteRestaurante);
        painelCampos.add(checkAbertoRestaurante);
        painelCampos.add(new JLabel(""));

        JButton botaoCadastrar = new JButton("Criar conta de Restaurante");
        botaoCadastrar.addActionListener(e -> cadastrarRestaurante());

        painel.add(painelCampos, BorderLayout.CENTER);
        painel.add(botaoCadastrar, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaMotoboy() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel painelCampos = new JPanel(new GridLayout(10, 2));
        campoNomeMotoboy = new JTextField();
        campoEmailMotoboy = new JTextField();
        campoSenhaMotoboy = new JPasswordField();
        campoEnderecoMotoboy = new JTextField();
        campoXMotoboy = new JTextField();
        campoYMotoboy = new JTextField();
        campoCpfMotoboy = new JTextField();
        campoFreteMinimoMotoboy = new JTextField();
        campoVolumeMaximoMotoboy = new JTextField();
        checkDisponivelMotoboy = new JCheckBox("Disponivel para entregas", true);

        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(campoNomeMotoboy);
        painelCampos.add(new JLabel("E-mail:"));
        painelCampos.add(campoEmailMotoboy);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(campoSenhaMotoboy);
        painelCampos.add(new JLabel("Endereco:"));
        painelCampos.add(campoEnderecoMotoboy);
        painelCampos.add(new JLabel("Coordenada X (km):"));
        painelCampos.add(campoXMotoboy);
        painelCampos.add(new JLabel("Coordenada Y (km):"));
        painelCampos.add(campoYMotoboy);
        painelCampos.add(new JLabel("CPF:"));
        painelCampos.add(campoCpfMotoboy);
        painelCampos.add(new JLabel("Frete minimo (R$):"));
        painelCampos.add(campoFreteMinimoMotoboy);
        painelCampos.add(new JLabel("Volume maximo (itens):"));
        painelCampos.add(campoVolumeMaximoMotoboy);
        painelCampos.add(checkDisponivelMotoboy);
        painelCampos.add(new JLabel(""));

        JButton botaoCadastrar = new JButton("Criar conta de Motoboy");
        botaoCadastrar.addActionListener(e -> cadastrarMotoboy());

        painel.add(painelCampos, BorderLayout.CENTER);
        painel.add(botaoCadastrar, BorderLayout.SOUTH);
        return painel;
    }

    private void cadastrarCliente() {
        try {
            Endereco endereco = lerEndereco(campoEnderecoCliente, campoXCliente, campoYCliente);
            usuarioServico.cadastrarCliente(
                    campoNomeCliente.getText(),
                    campoEmailCliente.getText(),
                    new String(campoSenhaCliente.getPassword()),
                    endereco,
                    campoCpfCliente.getText()
            );
            JOptionPane.showMessageDialog(this, "Conta criada. Entre com o seu e-mail e a sua senha.");
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "As coordenadas do endereco devem ser numeros inteiros.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cadastrarRestaurante() {
        try {
            Endereco endereco = lerEndereco(campoEnderecoRestaurante, campoXRestaurante, campoYRestaurante);
            int limite = Integer.parseInt(campoLimiteRestaurante.getText().trim());
            usuarioServico.cadastrarRestaurante(
                    campoNomeRestaurante.getText(),
                    campoEmailRestaurante.getText(),
                    new String(campoSenhaRestaurante.getPassword()),
                    endereco,
                    campoCnpjRestaurante.getText(),
                    campoTipoComidaRestaurante.getText(),
                    campoHorarioRestaurante.getText(),
                    checkAbertoRestaurante.isSelected(),
                    limite
            );
            JOptionPane.showMessageDialog(this, "Conta criada. Entre com o seu e-mail e a sua senha.");
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "As coordenadas e o limite de pedidos devem ser numeros inteiros.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cadastrarMotoboy() {
        try {
            Endereco endereco = lerEndereco(campoEnderecoMotoboy, campoXMotoboy, campoYMotoboy);
            double freteMinimo = Double.parseDouble(campoFreteMinimoMotoboy.getText().trim().replace(",", "."));
            int volumeMaximo = Integer.parseInt(campoVolumeMaximoMotoboy.getText().trim());
            usuarioServico.cadastrarMotoboy(
                    campoNomeMotoboy.getText(),
                    campoEmailMotoboy.getText(),
                    new String(campoSenhaMotoboy.getPassword()),
                    endereco,
                    campoCpfMotoboy.getText(),
                    checkDisponivelMotoboy.isSelected(),
                    freteMinimo,
                    volumeMaximo
            );
            JOptionPane.showMessageDialog(this, "Conta criada. Entre com o seu e-mail e a sua senha.");
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "As coordenadas, o frete minimo e o volume maximo devem ser numeros.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Endereco lerEndereco(JTextField campoDescricao, JTextField campoX, JTextField campoY)
            throws DadoInvalidoException {
        int x = Integer.parseInt(campoX.getText().trim());
        int y = Integer.parseInt(campoY.getText().trim());
        return new Endereco(campoDescricao.getText(), x, y);
    }
}

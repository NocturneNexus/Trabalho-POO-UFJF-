/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.gui;

import br.ufjf.dcc025.rufood.excecao.DadoInvalidoException;
import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import br.ufjf.dcc025.rufood.modelo.Cliente;
import br.ufjf.dcc025.rufood.modelo.Motoboy;
import br.ufjf.dcc025.rufood.modelo.Restaurante;
import br.ufjf.dcc025.rufood.modelo.Usuario;
import br.ufjf.dcc025.rufood.servico.UsuarioServico;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class TelaLogin extends JFrame {
    private final UsuarioServico usuarioServico;

    private JTextField campoEmail;
    private JPasswordField campoSenha;

    public TelaLogin() {
        this.usuarioServico = new UsuarioServico();

        setTitle("RUFood - Entrar");
        setSize(420, 170);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel painelCampos = new JPanel(new GridLayout(2, 2));
        campoEmail = new JTextField();
        campoSenha = new JPasswordField();
        painelCampos.add(new JLabel("E-mail:"));
        painelCampos.add(campoEmail);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(campoSenha);

        JPanel painelBotoes = new JPanel(new GridLayout(1, 2));
        JButton botaoEntrar = new JButton("Entrar");
        JButton botaoCriarConta = new JButton("Criar conta");
        botaoEntrar.addActionListener(e -> entrar());
        botaoCriarConta.addActionListener(e -> new TelaCadastroUsuario().setVisible(true));
        painelBotoes.add(botaoEntrar);
        painelBotoes.add(botaoCriarConta);

        add(new JLabel("Bem-vindo ao RUFood! Entre com o seu e-mail e a sua senha."), BorderLayout.NORTH);
        add(painelCampos, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(botaoEntrar);
    }

    private void entrar() {
        try {
            Usuario usuario = usuarioServico.autenticar(campoEmail.getText(), new String(campoSenha.getPassword()));
            campoSenha.setText("");
            abrirTelaDoPerfil(usuario);
        } catch (DadoInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirTelaDoPerfil(Usuario usuario) throws DadoInvalidoException {
        if (usuario.getPerfil().equals("CLIENTE")) {
            new TelaCliente((Cliente) usuario).setVisible(true);
        } else if (usuario.getPerfil().equals("RESTAURANTE")) {
            new TelaRestaurante((Restaurante) usuario).setVisible(true);
        } else if (usuario.getPerfil().equals("MOTOBOY")) {
            new TelaMotoboy((Motoboy) usuario).setVisible(true);
        }
    }
}

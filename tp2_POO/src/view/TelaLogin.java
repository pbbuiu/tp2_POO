package view;

import exception.AutenticacaoException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Administrador;
import model.Cliente;
import model.Usuario;
import service.LojaSistema;

// Tela inicial de login que autentica o usuário e abre o painel do Administrador ou do Cliente
public class TelaLogin extends JFrame {
    // Referência central aos serviços do sistema
    private final LojaSistema sistema;
    // Campos de entrada de login e senha
    private final JTextField txtLogin;
    private final JPasswordField txtSenha;

    // Monta toda a interface gráfica da janela de login
    public TelaLogin(LojaSistema sistema) {
        this.sistema = sistema;

        // Configurações básicas da janela
        setTitle("Loja Virtual - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 340);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Painel superior com título e subtítulo
        JPanel painelTopo = new JPanel(new BorderLayout());
        painelTopo.setBackground(EstiloUI.COR_FUNDO_CABECALHO);
        painelTopo.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel lblTitulo = new JLabel("Sistema de E-commerce em Java", SwingConstants.CENTER);
        lblTitulo.setFont(EstiloUI.FONTE_TITULO);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Acesse sua conta ou cadastre-se como cliente", SwingConstants.CENTER);
        lblSubtitulo.setFont(EstiloUI.FONTE_PADRAO);
        lblSubtitulo.setForeground(new Color(214, 234, 248));

        painelTopo.add(lblTitulo, BorderLayout.CENTER);
        painelTopo.add(lblSubtitulo, BorderLayout.SOUTH);

        // Painel central com formulário de login e senha
        JPanel painelCentro = new JPanel(new GridBagLayout());
        painelCentro.setBackground(EstiloUI.COR_FUNDO_CLARO);
        painelCentro.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Rótulo e campo de texto do login
        JLabel lblLogin = new JLabel("Login:");
        lblLogin.setFont(EstiloUI.FONTE_NEGRITO);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        painelCentro.add(lblLogin, gbc);

        txtLogin = new JTextField(18);
        txtLogin.setFont(EstiloUI.FONTE_PADRAO);
        txtLogin.setPreferredSize(new Dimension(220, 30));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        painelCentro.add(txtLogin, gbc);

        // Rótulo e campo mascarado da senha
        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setFont(EstiloUI.FONTE_NEGRITO);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        painelCentro.add(lblSenha, gbc);

        txtSenha = new JPasswordField(18);
        txtSenha.setFont(EstiloUI.FONTE_PADRAO);
        txtSenha.setPreferredSize(new Dimension(220, 30));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        painelCentro.add(txtSenha, gbc);

        // Painel de botões de entrar e cadastrar cliente
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        painelBotoes.setBackground(EstiloUI.COR_FUNDO_CLARO);

        JButton btnEntrar = EstiloUI.criarBotao("Entrar", EstiloUI.COR_PRIMARIA);
        JButton btnCadastrar = EstiloUI.criarBotao("Cadastrar Cliente", EstiloUI.COR_SUCESSO);

        // Liga os cliques dos botões às suas funções
        btnEntrar.addActionListener(e -> realizarLogin());
        btnCadastrar.addActionListener(e -> abrirCadastroCliente());

        painelBotoes.add(btnEntrar);
        painelBotoes.add(btnCadastrar);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 4, 6);
        painelCentro.add(painelBotoes, gbc);

        // Rodapé informativo exibindo as contas pré-cadastradas para teste rápido
        JPanel painelRodape = new JPanel(new BorderLayout());
        painelRodape.setBackground(new Color(235, 240, 245));
        painelRodape.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel lblDica = new JLabel(
                "<html><center>Contas iniciais — <b>Admin:</b> admin / admin123 &nbsp;|&nbsp; <b>Clientes:</b> maria, joao ou ana / 1234</center></html>",
                SwingConstants.CENTER);
        lblDica.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
        lblDica.setForeground(new Color(60, 70, 80));
        painelRodape.add(lblDica, BorderLayout.CENTER);

        // Adiciona os painéis à janela principal
        add(painelTopo, BorderLayout.NORTH);
        add(painelCentro, BorderLayout.CENTER);
        add(painelRodape, BorderLayout.SOUTH);

        // Permite acionar o botão Entrar pressionando a tecla Enter
        getRootPane().setDefaultButton(btnEntrar);
    }

    // Valida credenciais no serviço e direciona o usuário à tela do seu perfil via downcasting
    private void realizarLogin() {
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());

        try {
            Usuario usuario = sistema.getAutenticacaoService().login(login, senha);

            // Uso explícito de downcasting para identificar o tipo real do usuário
            if (usuario instanceof Administrador) {
                Administrador admin = (Administrador) usuario;
                new TelaAdministrador(sistema, admin).setVisible(true);
                dispose();
            } else if (usuario instanceof Cliente) {
                Cliente cliente = (Cliente) usuario;
                new TelaCliente(sistema, cliente).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Perfil de usuário não reconhecido.",
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (AutenticacaoException ex) {
            // Mostra aviso amigável e limpa o campo de senha em caso de erro
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Falha na Autenticação", JOptionPane.ERROR_MESSAGE);
            txtSenha.setText("");
            txtSenha.requestFocus();
        }
    }

    // Abre o diálogo de cadastro de cliente e preenche o login após concluir
    private void abrirCadastroCliente() {
        DialogCadastroCliente dialog = new DialogCadastroCliente(this, sistema);
        dialog.setVisible(true);
        if (dialog.getLoginCadastrado() != null) {
            txtLogin.setText(dialog.getLoginCadastrado());
            txtSenha.setText("");
            txtSenha.requestFocus();
        }
    }
}

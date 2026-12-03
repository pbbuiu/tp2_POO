package view;

import exception.AutenticacaoException;
import exception.PersistenciaException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.Cliente;
import service.LojaSistema;

// Janela modal (JDialog) para o próprio cliente realizar seu cadastro no sistema
public class DialogCadastroCliente extends JDialog {
    // Referência aos serviços da loja
    private final LojaSistema sistema;
    // Campos do formulário de cadastro
    private final JTextField txtNome;
    private final JTextField txtLogin;
    private final JPasswordField txtSenha;
    private final JPasswordField txtConfirmarSenha;
    // Guarda o login criado para facilitar o preenchimento na TelaLogin
    private String loginCadastrado;

    // Constrói a interface do formulário de cadastro de cliente
    public DialogCadastroCliente(Frame owner, LojaSistema sistema) {
        super(owner, "Cadastro de Novo Cliente", true);
        this.sistema = sistema;

        // Configurações da janela modal
        setSize(420, 300);
        setLocationRelativeTo(owner);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // Painel central com layout em grade para os campos
        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Inicialização dos campos de entrada
        txtNome = new JTextField(20);
        txtLogin = new JTextField(20);
        txtSenha = new JPasswordField(20);
        txtConfirmarSenha = new JPasswordField(20);

        // Adiciona os rótulos e campos no formulário
        adicionarCampo(painelForm, gbc, 0, "Nome completo:", txtNome);
        adicionarCampo(painelForm, gbc, 1, "Login:", txtLogin);
        adicionarCampo(painelForm, gbc, 2, "Senha (mín. 4 caracteres):", txtSenha);
        adicionarCampo(painelForm, gbc, 3, "Confirmar senha:", txtConfirmarSenha);

        // Barra inferior com botões Cancelar e Cadastrar
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancelar = EstiloUI.criarBotao("Cancelar", EstiloUI.COR_SECUNDARIA);
        JButton btnSalvar = EstiloUI.criarBotao("Cadastrar", EstiloUI.COR_SUCESSO);

        // Ações dos botões
        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> realizarCadastro());

        painelBotoes.add(btnCancelar);
        painelBotoes.add(btnSalvar);

        // Monta o diálogo
        add(painelForm, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnSalvar);
    }

    // Helper que posiciona um rótulo e um campo de texto em uma linha do formulário
    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int linha, String rotulo, JTextField campo) {
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(EstiloUI.FONTE_PADRAO);
        painel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        campo.setFont(EstiloUI.FONTE_PADRAO);
        painel.add(campo, gbc);
    }

    // Valida os campos preenchidos e solicita o cadastro do cliente ao AutenticacaoService
    private void realizarCadastro() {
        String nome = txtNome.getText().trim();
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());
        String confirmar = new String(txtConfirmarSenha.getPassword());

        // Confere se a senha digitada coincide com a confirmação
        if (!senha.equals(confirmar)) {
            JOptionPane.showMessageDialog(this,
                    "As senhas informadas não conferem.",
                    "Erro de Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Salva o novo cliente na memória e no arquivo usuarios.txt
            Cliente novo = sistema.getAutenticacaoService().cadastrarCliente(nome, login, senha);
            this.loginCadastrado = novo.getLogin();
            JOptionPane.showMessageDialog(this,
                    "Cliente '" + novo.getNome() + "' cadastrado com sucesso!\nVocê já pode fazer login.",
                    "Cadastro Realizado", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (AutenticacaoException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no Cadastro", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro ao Salvar Dados", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Retorna o login cadastrado (ou null se o diálogo foi cancelado)
    public String getLoginCadastrado() {
        return loginCadastrado;
    }
}

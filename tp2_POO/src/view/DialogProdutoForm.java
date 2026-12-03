package view;

import exception.PersistenciaException;
import exception.ProdutoNaoEncontradoException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import model.Produto;
import model.ProdutoDigital;
import model.ProdutoFisico;
import service.LojaSistema;

// Janela modal (JDialog) usada pelo administrador para cadastrar ou editar produtos físicos e digitais
public class DialogProdutoForm extends JDialog {
    // Identificadores dos cartões do CardLayout
    private static final String CARD_FISICO = "Físico";
    private static final String CARD_DIGITAL = "Digital";

    // Referência aos serviços e ao produto em edição (null quando for cadastro novo)
    private final LojaSistema sistema;
    private final Produto produtoEdicao;
    // Indica à TelaAdministrador se o produto foi salvo com sucesso
    private boolean salvo;

    // Campos comuns a qualquer produto
    private final JComboBox<String> cbTipo;
    private final JTextField txtCodigo;
    private final JTextField txtNome;
    private final JTextField txtCategoria;
    private final JTextField txtPreco;
    private final JTextArea txtDescricao;

    // Campos específicos de ProdutoFisico
    private final JTextField txtEstoque;
    private final JTextField txtPeso;

    // Campos específicos de ProdutoDigital
    private final JTextField txtTamArquivo;
    private final JTextField txtLink;

    // Layout alternável que exibe apenas os campos do tipo selecionado
    private final CardLayout cardLayout;
    private final JPanel painelEspecifico;

    // Monta o formulário de cadastro/edição de produto
    public DialogProdutoForm(Frame owner, LojaSistema sistema, Produto produtoEdicao) {
        super(owner, produtoEdicao == null ? "Cadastrar Novo Produto" : "Editar Produto", true);
        this.sistema = sistema;
        this.produtoEdicao = produtoEdicao;
        this.salvo = false;

        // Configurações básicas do diálogo
        setSize(520, 480);
        setLocationRelativeTo(owner);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // Painel principal com os campos gerais do produto
        JPanel painelPrincipal = new JPanel(new GridBagLayout());
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 18, 10, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Seletor do tipo de produto (Físico ou Digital)
        cbTipo = new JComboBox<>(new String[]{CARD_FISICO, CARD_DIGITAL});
        cbTipo.setFont(EstiloUI.FONTE_PADRAO);

        // Campos de texto comuns
        txtCodigo = new JTextField(10);
        txtNome = new JTextField(25);
        txtCategoria = new JTextField(20);
        txtPreco = new JTextField(12);
        txtDescricao = new JTextArea(3, 25);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        txtDescricao.setFont(EstiloUI.FONTE_PADRAO);

        // Adiciona os campos gerais ao painel
        adicionarLinha(painelPrincipal, gbc, 0, "Tipo de Produto:", cbTipo);
        adicionarLinha(painelPrincipal, gbc, 1, "Código:", txtCodigo);
        adicionarLinha(painelPrincipal, gbc, 2, "Nome:", txtNome);
        adicionarLinha(painelPrincipal, gbc, 3, "Categoria:", txtCategoria);
        adicionarLinha(painelPrincipal, gbc, 4, "Preço (R$):", txtPreco);

        // Área de texto com rolagem para a descrição
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblDesc = new JLabel("Descrição:");
        lblDesc.setFont(EstiloUI.FONTE_PADRAO);
        painelPrincipal.add(lblDesc, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        painelPrincipal.add(new JScrollPane(txtDescricao), gbc);
        gbc.anchor = GridBagConstraints.CENTER;

        // Painel dinâmico com CardLayout para alternar atributos específicos
        cardLayout = new CardLayout();
        painelEspecifico = new JPanel(cardLayout);
        painelEspecifico.setBorder(BorderFactory.createTitledBorder("Atributos Específicos do Tipo"));

        // Cartão de campos de ProdutoFisico (estoque e peso)
        JPanel cardFisico = new JPanel(new GridBagLayout());
        GridBagConstraints gf = new GridBagConstraints();
        gf.insets = new Insets(5, 5, 5, 5);
        gf.fill = GridBagConstraints.HORIZONTAL;
        txtEstoque = new JTextField(10);
        txtPeso = new JTextField(10);
        adicionarLinha(cardFisico, gf, 0, "Estoque (unidades):", txtEstoque);
        adicionarLinha(cardFisico, gf, 1, "Peso (kg):", txtPeso);

        // Cartão de campos de ProdutoDigital (tamanho em MB e link)
        JPanel cardDigital = new JPanel(new GridBagLayout());
        GridBagConstraints gd = new GridBagConstraints();
        gd.insets = new Insets(5, 5, 5, 5);
        gd.fill = GridBagConstraints.HORIZONTAL;
        txtTamArquivo = new JTextField(10);
        txtLink = new JTextField(25);
        adicionarLinha(cardDigital, gd, 0, "Tamanho do Arquivo (MB):", txtTamArquivo);
        adicionarLinha(cardDigital, gd, 1, "Link para Download:", txtLink);

        // Registra os dois cartões no CardLayout
        painelEspecifico.add(cardFisico, CARD_FISICO);
        painelEspecifico.add(cardDigital, CARD_DIGITAL);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 5, 0);
        painelPrincipal.add(painelEspecifico, gbc);

        // Troca automaticamente os campos específicos ao mudar o tipo no combo
        cbTipo.addActionListener(e -> cardLayout.show(painelEspecifico, (String) cbTipo.getSelectedItem()));

        // Barra inferior com botões Cancelar e Salvar
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancelar = EstiloUI.criarBotao("Cancelar", EstiloUI.COR_SECUNDARIA);
        JButton btnSalvar = EstiloUI.criarBotao("Salvar Produto", EstiloUI.COR_SUCESSO);

        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> salvarProduto());

        painelBotoes.add(btnCancelar);
        painelBotoes.add(btnSalvar);

        add(painelPrincipal, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // Preenche valores iniciais (novo código sugerido ou dados do produto em edição)
        preencherCampos();
    }

    // Helper para adicionar um rótulo e um componente em uma linha da grade
    private void adicionarLinha(JPanel painel, GridBagConstraints gbc, int linha, String rotulo, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(EstiloUI.FONTE_PADRAO);
        painel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        comp.setFont(EstiloUI.FONTE_PADRAO);
        painel.add(comp, gbc);
    }

    // Carrega os dados nos campos: sugere código se for novo ou preenche dados existentes se for edição
    private void preencherCampos() {
        if (produtoEdicao == null) {
            txtCodigo.setText(String.valueOf(sistema.getProdutoService().gerarProximoCodigo()));
            cardLayout.show(painelEspecifico, CARD_FISICO);
            return;
        }

        // Preenche os campos comuns e trava o código para não alterar a chave do produto
        txtCodigo.setText(String.valueOf(produtoEdicao.getCodigo()));
        txtCodigo.setEditable(false);
        txtNome.setText(produtoEdicao.getNome());
        txtCategoria.setText(produtoEdicao.getCategoria());
        txtPreco.setText(String.format(Locale.US, "%.2f", produtoEdicao.getPreco()));
        txtDescricao.setText(produtoEdicao.getDescricao());

        // Downcasting para preencher os atributos específicos conforme o tipo real do produto
        if (produtoEdicao instanceof ProdutoFisico) {
            ProdutoFisico pf = (ProdutoFisico) produtoEdicao;
            cbTipo.setSelectedItem(CARD_FISICO);
            cbTipo.setEnabled(false);
            txtEstoque.setText(String.valueOf(pf.getEstoque()));
            txtPeso.setText(String.format(Locale.US, "%.2f", pf.getPeso()));
            cardLayout.show(painelEspecifico, CARD_FISICO);
        } else if (produtoEdicao instanceof ProdutoDigital) {
            ProdutoDigital pd = (ProdutoDigital) produtoEdicao;
            cbTipo.setSelectedItem(CARD_DIGITAL);
            cbTipo.setEnabled(false);
            txtTamArquivo.setText(String.format(Locale.US, "%.2f", pd.getTamArquivoMB()));
            txtLink.setText(pd.getLink());
            cardLayout.show(painelEspecifico, CARD_DIGITAL);
        }
    }

    // Converte texto (aceitando vírgula ou ponto) para double com mensagem de erro amigável
    private double parseDouble(String valor, String nomeCampo) {
        String normalizado = valor.trim().replace(",", ".");
        try {
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido para o campo '" + nomeCampo + "'.");
        }
    }

    // Converte texto para inteiro com mensagem de erro amigável
    private int parseInt(String valor, String nomeCampo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número inteiro inválido para o campo '" + nomeCampo + "'.");
        }
    }

    // Lê e valida o formulário, cadastra ou atualiza o produto no ProdutoService e fecha o diálogo
    private void salvarProduto() {
        try {
            int codigo = parseInt(txtCodigo.getText(), "Código");
            if (codigo <= 0) {
                throw new IllegalArgumentException("O código do produto deve ser maior que zero.");
            }
            String nome = txtNome.getText().trim();
            String categoria = txtCategoria.getText().trim();
            double preco = parseDouble(txtPreco.getText(), "Preço");
            String descricao = txtDescricao.getText().trim();

            String tipoSelecionado = (String) cbTipo.getSelectedItem();

            if (produtoEdicao == null) {
                // Instancia ProdutoFisico ou ProdutoDigital conforme a escolha no combo
                Produto novo;
                if (CARD_FISICO.equals(tipoSelecionado)) {
                    int estoque = parseInt(txtEstoque.getText(), "Estoque");
                    double peso = parseDouble(txtPeso.getText(), "Peso");
                    novo = new ProdutoFisico(nome, preco, codigo, descricao, categoria, estoque, peso);
                } else {
                    double tamMB = parseDouble(txtTamArquivo.getText(), "Tamanho do Arquivo");
                    String link = txtLink.getText().trim();
                    novo = new ProdutoDigital(nome, preco, codigo, descricao, categoria, tamMB, link);
                }
                sistema.getProdutoService().cadastrarProduto(novo);
                JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!",
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Atualiza os dados comuns do produto já existente
                produtoEdicao.setNome(nome);
                produtoEdicao.setCategoria(categoria);
                produtoEdicao.setPreco(preco);
                produtoEdicao.setDescricao(descricao);

                // Downcasting para atualizar os campos específicos de cada subclasse
                if (produtoEdicao instanceof ProdutoFisico) {
                    ProdutoFisico pf = (ProdutoFisico) produtoEdicao;
                    pf.setEstoque(parseInt(txtEstoque.getText(), "Estoque"));
                    pf.setPeso(parseDouble(txtPeso.getText(), "Peso"));
                } else if (produtoEdicao instanceof ProdutoDigital) {
                    ProdutoDigital pd = (ProdutoDigital) produtoEdicao;
                    pd.setTamArquivoMB(parseDouble(txtTamArquivo.getText(), "Tamanho do Arquivo"));
                    pd.setLink(txtLink.getText().trim());
                }

                sistema.getProdutoService().atualizarProduto(produtoEdicao);
                JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso!",
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }

            this.salvo = true;
            dispose();
        } catch (IllegalArgumentException | ProdutoNaoEncontradoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dados Inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Informa se o usuário concluiu o salvamento do produto
    public boolean isSalvo() {
        return salvo;
    }
}

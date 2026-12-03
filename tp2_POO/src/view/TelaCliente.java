package view;

import exception.EstoqueInsuficienteException;
import exception.PedidoInvalidoException;
import exception.PersistenciaException;
import exception.ProdutoNaoEncontradoException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.Carrinho;
import model.Cliente;
import model.FormaPagamento;
import model.ItemCarrinho;
import model.PagamentoBoleto;
import model.PagamentoCartao;
import model.PagamentoPix;
import model.Pedido;
import model.Produto;
import model.ProdutoDigital;
import model.ProdutoFisico;
import service.LojaSistema;

// Tela principal do perfil Cliente com abas de Catálogo, Carrinho/Checkout e Meus Pedidos
public class TelaCliente extends JFrame {
    // Referência aos serviços e ao cliente autenticado
    private final LojaSistema sistema;
    private final Cliente cliente;

    // Container de abas da tela
    private final JTabbedPane abas;

    // Componentes da aba Catálogo de Produtos
    private JTextField txtBusca;
    private JComboBox<String> cbCategoria;
    private JComboBox<String> cbTipo;
    private DefaultTableModel modeloCatalogo;
    private JTable tabelaCatalogo;
    private JTextArea txtDetalhesProduto;
    private JSpinner spnQtdAdicionar;

    // Componentes da aba Carrinho e Finalização
    private DefaultTableModel modeloCarrinho;
    private JTable tabelaCarrinho;
    private JSpinner spnQtdAlterar;
    private JRadioButton rbPix;
    private JRadioButton rbCartao;
    private JRadioButton rbBoleto;
    private JComboBox<String> cbParcelas;
    private JLabel lblSubtotal;
    private JLabel lblFrete;
    private JLabel lblDetalhesPag;
    private JLabel lblValorFinal;

    // Componentes da aba Meus Pedidos
    private DefaultTableModel modeloPedidos;
    private JTable tabelaPedidos;

    // Constrói a janela do cliente e carrega os dados iniciais das abas
    public TelaCliente(LojaSistema sistema, Cliente cliente) {
        this.sistema = sistema;
        this.cliente = cliente;

        // Configurações principais da janela
        setTitle("Loja Virtual - Área do Cliente (" + cliente.getNome() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 660);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Adiciona o cabeçalho com boas-vindas e botão de logout
        add(criarCabecalho(), BorderLayout.NORTH);

        // Cria as 3 abas principais do cliente
        abas = new JTabbedPane();
        abas.setFont(EstiloUI.FONTE_NEGRITO);
        abas.addTab("Catálogo de Produtos", criarAbaCatalogo());
        abas.addTab("Carrinho de Compras", criarAbaCarrinho());
        abas.addTab("Meus Pedidos", criarAbaMeusPedidos());

        // Recarrega os dados da aba sempre que o cliente alternar entre elas
        abas.addChangeListener(e -> {
            int idx = abas.getSelectedIndex();
            if (idx == 0) {
                atualizarTabelaCatalogo();
            } else if (idx == 1) {
                atualizarTabelaCarrinho();
            } else if (idx == 2) {
                atualizarTabelaPedidos();
            }
        });

        add(abas, BorderLayout.CENTER);

        // Popula filtros e tabelas ao abrir a tela
        carregarCategoriasFiltro();
        atualizarTabelaCatalogo();
        atualizarTabelaCarrinho();
        atualizarTabelaPedidos();
    }

    // Cria a barra superior com o nome do cliente logado e o botão Sair
    private JPanel criarCabecalho() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(EstiloUI.COR_FUNDO_CABECALHO);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblBemVindo = new JLabel("Bem-vindo(a), " + cliente.getNome() + "  [" + cliente.getTipoPerfil() + "]");
        lblBemVindo.setFont(EstiloUI.FONTE_TITULO);
        lblBemVindo.setForeground(Color.WHITE);

        // Botão que encerra a sessão atual e volta para a tela de login
        JButton btnSair = EstiloUI.criarBotao("Sair (Logout)", EstiloUI.COR_PERIGO);
        btnSair.addActionListener(e -> {
            dispose();
            new TelaLogin(sistema).setVisible(true);
        });

        header.add(lblBemVindo, BorderLayout.WEST);
        header.add(btnSair, BorderLayout.EAST);
        return header;
    }

    // Monta a aba de consulta ao catálogo com filtros, tabela e painel de detalhes/compra
    private JPanel criarAbaCatalogo() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Barra superior de busca por texto, categoria e tipo de produto
        JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        painelFiltro.setBorder(BorderFactory.createTitledBorder("Consultar Catálogo"));

        txtBusca = new JTextField(18);
        txtBusca.setFont(EstiloUI.FONTE_PADRAO);
        cbCategoria = new JComboBox<>();
        cbCategoria.setFont(EstiloUI.FONTE_PADRAO);
        cbTipo = new JComboBox<>(new String[]{"Todos", "Físico", "Digital"});
        cbTipo.setFont(EstiloUI.FONTE_PADRAO);

        JButton btnBuscar = EstiloUI.criarBotao("Filtrar", EstiloUI.COR_PRIMARIA);
        JButton btnLimpar = EstiloUI.criarBotao("Limpar", EstiloUI.COR_SECUNDARIA);

        // Eventos dos botões de filtro
        btnBuscar.addActionListener(e -> atualizarTabelaCatalogo());
        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            cbCategoria.setSelectedIndex(0);
            cbTipo.setSelectedIndex(0);
            atualizarTabelaCatalogo();
        });

        painelFiltro.add(new JLabel("Buscar:"));
        painelFiltro.add(txtBusca);
        painelFiltro.add(new JLabel("Categoria:"));
        painelFiltro.add(cbCategoria);
        painelFiltro.add(new JLabel("Tipo:"));
        painelFiltro.add(cbTipo);
        painelFiltro.add(btnBuscar);
        painelFiltro.add(btnLimpar);

        // Tabela somente leitura que lista os produtos disponíveis
        modeloCatalogo = new DefaultTableModel(
                new String[]{"Código", "Nome", "Tipo", "Categoria", "Preço", "Estoque", "Detalhes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaCatalogo = new JTable(modeloCatalogo);
        EstiloUI.configurarTabela(tabelaCatalogo);
        tabelaCatalogo.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabelaCatalogo.getColumnModel().getColumn(1).setPreferredWidth(210);
        tabelaCatalogo.getColumnModel().getColumn(2).setPreferredWidth(65);
        tabelaCatalogo.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabelaCatalogo.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabelaCatalogo.getColumnModel().getColumn(5).setPreferredWidth(75);
        tabelaCatalogo.getColumnModel().getColumn(6).setPreferredWidth(240);

        // Atualiza a caixa de detalhes ao clicar em um produto da tabela
        tabelaCatalogo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                exibirDetalhesProdutoSelecionado();
            }
        });

        // Painel inferior com descrição completa do produto e botão de adicionar ao carrinho
        JPanel painelInferior = new JPanel(new BorderLayout(10, 5));
        painelInferior.setBorder(BorderFactory.createTitledBorder("Detalhes do Produto e Compra"));

        txtDetalhesProduto = new JTextArea(4, 50);
        txtDetalhesProduto.setEditable(false);
        txtDetalhesProduto.setLineWrap(true);
        txtDetalhesProduto.setWrapStyleWord(true);
        txtDetalhesProduto.setFont(EstiloUI.FONTE_PADRAO);
        txtDetalhesProduto.setText("Selecione um produto na tabela acima para visualizar descrição completa e regras de frete.");

        JPanel painelAcao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        painelAcao.add(new JLabel("Quantidade:"));
        spnQtdAdicionar = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spnQtdAdicionar.setPreferredSize(new Dimension(65, 28));
        painelAcao.add(spnQtdAdicionar);

        JButton btnAdicionar = EstiloUI.criarBotao("Adicionar ao Carrinho", EstiloUI.COR_SUCESSO);
        btnAdicionar.addActionListener(e -> adicionarSelecionadoAoCarrinho());
        painelAcao.add(btnAdicionar);

        painelInferior.add(new JScrollPane(txtDetalhesProduto), BorderLayout.CENTER);
        painelInferior.add(painelAcao, BorderLayout.EAST);

        painel.add(painelFiltro, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaCatalogo), BorderLayout.CENTER);
        painel.add(painelInferior, BorderLayout.SOUTH);
        return painel;
    }

    // Monta a aba do carrinho com edição de itens, seleção de pagamento e cálculo em tempo real
    private JPanel criarAbaCarrinho() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Tabela com os itens atualmente no carrinho
        modeloCarrinho = new DefaultTableModel(
                new String[]{"Código", "Produto", "Tipo", "Preço Unit.", "Quantidade", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaCarrinho = new JTable(modeloCarrinho);
        EstiloUI.configurarTabela(tabelaCarrinho);

        // Preenche o spinner de quantidade ao selecionar um item na tabela do carrinho
        tabelaCarrinho.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelaCarrinho.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                int modelRow = tabelaCarrinho.convertRowIndexToModel(row);
                int qtd = (int) modeloCarrinho.getValueAt(modelRow, 4);
                spnQtdAlterar.setValue(qtd);
            }
        });

        // Barra de botões para alterar quantidade, remover item ou limpar o carrinho
        JPanel painelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        painelControles.setBorder(BorderFactory.createTitledBorder("Gerenciar Itens do Carrinho"));

        painelControles.add(new JLabel("Nova quantidade:"));
        spnQtdAlterar = new JSpinner(new SpinnerNumberModel(1, 0, 999, 1));
        spnQtdAlterar.setPreferredSize(new Dimension(65, 28));
        painelControles.add(spnQtdAlterar);

        JButton btnAlterarQtd = EstiloUI.criarBotao("Atualizar Qtd", EstiloUI.COR_PRIMARIA);
        JButton btnRemover = EstiloUI.criarBotao("Remover Item", EstiloUI.COR_PERIGO);
        JButton btnLimpar = EstiloUI.criarBotao("Limpar Carrinho", EstiloUI.COR_SECUNDARIA);

        btnAlterarQtd.addActionListener(e -> alterarQuantidadeSelecionada());
        btnRemover.addActionListener(e -> removerItemSelecionado());
        btnLimpar.addActionListener(e -> {
            if (!cliente.getCarrinho().estaVazio()) {
                cliente.getCarrinho().limpar();
                atualizarTabelaCarrinho();
            }
        });

        painelControles.add(btnAlterarQtd);
        painelControles.add(btnRemover);
        painelControles.add(btnLimpar);

        // Painel inferior com seleção da forma de pagamento e resumo financeiro calculado
        JPanel painelCheckout = new JPanel(new BorderLayout(12, 8));
        painelCheckout.setBorder(BorderFactory.createTitledBorder("Forma de Pagamento e Resumo da Compra"));

        // Radio buttons de Pix, Cartão (com combo de parcelas) e Boleto
        JPanel painelPagamento = new JPanel(new GridBagLayout());
        GridBagConstraints gp = new GridBagConstraints();
        gp.insets = new Insets(4, 6, 4, 6);
        gp.anchor = GridBagConstraints.WEST;

        rbPix = new JRadioButton("Pix (5% de desconto sobre o total)", true);
        rbCartao = new JRadioButton("Cartão de Crédito (até 3x sem juros; 4x a 6x com 2% a.m.)");
        rbBoleto = new JRadioButton("Boleto Bancário (sem desconto e sem juros — aguarda confirmação)");
        rbPix.setFont(EstiloUI.FONTE_PADRAO);
        rbCartao.setFont(EstiloUI.FONTE_PADRAO);
        rbBoleto.setFont(EstiloUI.FONTE_PADRAO);

        // Agrupa os botões de rádio para permitir apenas uma opção marcada por vez
        ButtonGroup grupoPag = new ButtonGroup();
        grupoPag.add(rbPix);
        grupoPag.add(rbCartao);
        grupoPag.add(rbBoleto);

        // Seletor de parcelas (1x até 6x), habilitado apenas quando Cartão estiver marcado
        cbParcelas = new JComboBox<>(new String[]{
                "1x (sem juros)",
                "2x (sem juros)",
                "3x (sem juros)",
                "4x (juros 2% a.m.)",
                "5x (juros 2% a.m.)",
                "6x (juros 2% a.m.)"
        });
        cbParcelas.setFont(EstiloUI.FONTE_PADRAO);
        cbParcelas.setEnabled(false);

        gp.gridx = 0;
        gp.gridy = 0;
        gp.gridwidth = 2;
        painelPagamento.add(rbPix, gp);

        gp.gridy = 1;
        gp.gridwidth = 1;
        painelPagamento.add(rbCartao, gp);

        gp.gridx = 1;
        painelPagamento.add(cbParcelas, gp);

        gp.gridx = 0;
        gp.gridy = 2;
        gp.gridwidth = 2;
        painelPagamento.add(rbBoleto, gp);

        // Recalcula automaticamente os totais ao alterar o pagamento ou o número de parcelas
        rbPix.addActionListener(e -> {
            cbParcelas.setEnabled(false);
            atualizarResumoValores();
        });
        rbCartao.addActionListener(e -> {
            cbParcelas.setEnabled(true);
            atualizarResumoValores();
        });
        rbBoleto.addActionListener(e -> {
            cbParcelas.setEnabled(false);
            atualizarResumoValores();
        });
        cbParcelas.addActionListener(e -> atualizarResumoValores());

        // Labels com subtotal, frete, regra de pagamento, valor final e botão Finalizar Pedido
        JPanel painelTotais = new JPanel(new GridBagLayout());
        painelTotais.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        GridBagConstraints gt = new GridBagConstraints();
        gt.insets = new Insets(3, 4, 3, 4);
        gt.anchor = GridBagConstraints.EAST;

        lblSubtotal = new JLabel("Subtotal: R$ 0,00");
        lblSubtotal.setFont(EstiloUI.FONTE_PADRAO);
        lblFrete = new JLabel("Frete: R$ 0,00");
        lblFrete.setFont(EstiloUI.FONTE_PADRAO);
        lblDetalhesPag = new JLabel("Pagamento: Pix");
        lblDetalhesPag.setFont(EstiloUI.FONTE_PADRAO);
        lblValorFinal = new JLabel("Total Final: R$ 0,00");
        lblValorFinal.setFont(EstiloUI.FONTE_TITULO);
        lblValorFinal.setForeground(EstiloUI.COR_SUCESSO);

        JButton btnFinalizar = EstiloUI.criarBotao("Finalizar Pedido", EstiloUI.COR_SUCESSO);
        btnFinalizar.addActionListener(e -> finalizarPedido());

        gt.gridx = 0;
        gt.gridy = 0;
        painelTotais.add(lblSubtotal, gt);
        gt.gridy = 1;
        painelTotais.add(lblFrete, gt);
        gt.gridy = 2;
        painelTotais.add(lblDetalhesPag, gt);
        gt.gridy = 3;
        painelTotais.add(lblValorFinal, gt);
        gt.gridy = 4;
        gt.insets = new Insets(10, 4, 4, 4);
        painelTotais.add(btnFinalizar, gt);

        painelCheckout.add(painelPagamento, BorderLayout.CENTER);
        painelCheckout.add(painelTotais, BorderLayout.EAST);

        JPanel painelCentro = new JPanel(new BorderLayout(5, 5));
        painelCentro.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);
        painelCentro.add(painelControles, BorderLayout.SOUTH);

        painel.add(painelCentro, BorderLayout.CENTER);
        painel.add(painelCheckout, BorderLayout.SOUTH);
        return painel;
    }

    // Monta a aba de histórico de pedidos do cliente com visualização de resumo e cancelamento
    private JPanel criarAbaMeusPedidos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Tabela com os pedidos realizados pelo cliente logado
        modeloPedidos = new DefaultTableModel(
                new String[]{"Pedido #", "Data/Hora", "Itens", "Forma de Pagamento", "Subtotal", "Frete", "Valor Final", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaPedidos = new JTable(modeloPedidos);
        EstiloUI.configurarTabela(tabelaPedidos);

        // Botões inferiores de atualizar, ver resumo e cancelar pedido
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnAtualizar = EstiloUI.criarBotao("Atualizar Lista", EstiloUI.COR_SECUNDARIA);
        JButton btnResumo = EstiloUI.criarBotao("Ver Resumo Completo", EstiloUI.COR_PRIMARIA);
        JButton btnCancelar = EstiloUI.criarBotao("Cancelar Pedido", EstiloUI.COR_PERIGO);

        btnAtualizar.addActionListener(e -> atualizarTabelaPedidos());
        btnResumo.addActionListener(e -> visualizarResumoPedidoSelecionado());
        btnCancelar.addActionListener(e -> cancelarPedidoSelecionado());

        painelBotoes.add(btnAtualizar);
        painelBotoes.add(btnResumo);
        painelBotoes.add(btnCancelar);

        painel.add(new JScrollPane(tabelaPedidos), BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        return painel;
    }

    // Carrega no combo de filtro todas as categorias distintas cadastradas no catálogo
    private void carregarCategoriasFiltro() {
        cbCategoria.removeAllItems();
        cbCategoria.addItem("Todas");
        for (String cat : sistema.getProdutoService().listarCategorias()) {
            cbCategoria.addItem(cat);
        }
    }

    // Recarrega a tabela do catálogo aplicando os filtros de busca, categoria e tipo
    private void atualizarTabelaCatalogo() {
        modeloCatalogo.setRowCount(0);
        String termo = txtBusca.getText();
        String categoria = (String) cbCategoria.getSelectedItem();
        String tipo = (String) cbTipo.getSelectedItem();

        List<Produto> produtos = sistema.getProdutoService().filtrarProdutos(termo, categoria, tipo);
        for (Produto p : produtos) {
            // Mostra "Ilimitado" para produtos digitais e o saldo atual para produtos físicos
            String estoqueStr = (p instanceof ProdutoDigital) ? "Ilimitado" : String.valueOf(p.getEstoque());
            modeloCatalogo.addRow(new Object[]{
                    p.getCodigo(),
                    p.getNome(),
                    p.getTipoProduto(),
                    p.getCategoria(),
                    EstiloUI.formatarMoeda(p.getPreco()),
                    estoqueStr,
                    p.getDetalhesEspecificos()
            });
        }
    }

    // Mostra descrição e regras específicas (frete/peso ou tamanho/download) do produto selecionado
    private void exibirDetalhesProdutoSelecionado() {
        int row = tabelaCatalogo.getSelectedRow();
        if (row < 0) {
            return;
        }
        int modelRow = tabelaCatalogo.convertRowIndexToModel(row);
        int codigo = (int) modeloCatalogo.getValueAt(modelRow, 0);

        try {
            Produto p = sistema.getProdutoService().buscarPorCodigo(codigo);
            StringBuilder sb = new StringBuilder();
            sb.append(p.getNome()).append(" (Código ").append(p.getCodigo()).append(") — ")
              .append(p.getCategoria()).append(" | ").append(EstiloUI.formatarMoeda(p.getPreco())).append("\n");
            sb.append("Descrição: ").append(p.getDescricao()).append("\n");

            // Downcasting para exibir informações específicas e regra de frete de cada tipo
            if (p instanceof ProdutoFisico) {
                ProdutoFisico pf = (ProdutoFisico) p;
                double freteUnit = pf.calcularFrete(0.0);
                sb.append(String.format(Locale.forLanguageTag("pt-BR"),
                        "Produto Físico | Peso: %.2f kg | Estoque disponível: %d un. | Frete unitário: %s (Grátis em pedidos >= R$ 300,00)",
                        pf.getPeso(), pf.getEstoque(), EstiloUI.formatarMoeda(freteUnit)));
            } else if (p instanceof ProdutoDigital) {
                ProdutoDigital pd = (ProdutoDigital) p;
                sb.append(String.format(Locale.forLanguageTag("pt-BR"),
                        "Produto Digital | Tamanho: %.1f MB | Estoque: Ilimitado | Sem cobrança de frete (link liberado após pagamento)",
                        pd.getTamArquivoMB()));
            }
            txtDetalhesProduto.setText(sb.toString());
        } catch (ProdutoNaoEncontradoException ex) {
            txtDetalhesProduto.setText(ex.getMessage());
        }
    }

    // Adiciona o produto selecionado no catálogo ao carrinho respeitando o limite de estoque
    private void adicionarSelecionadoAoCarrinho() {
        int row = tabelaCatalogo.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto no catálogo primeiro.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabelaCatalogo.convertRowIndexToModel(row);
        int codigo = (int) modeloCatalogo.getValueAt(modelRow, 0);
        int quantidade = (int) spnQtdAdicionar.getValue();

        try {
            Produto p = sistema.getProdutoService().buscarPorCodigo(codigo);
            cliente.getCarrinho().adicionarProduto(p, quantidade);
            atualizarTabelaCarrinho();
            JOptionPane.showMessageDialog(this,
                    quantidade + "x '" + p.getNome() + "' adicionado(s) ao carrinho!",
                    "Carrinho Atualizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (EstoqueInsuficienteException | ProdutoNaoEncontradoException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Não foi possível adicionar", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Atualiza a tabela de itens do carrinho, o contador da aba e os totais calculados
    private void atualizarTabelaCarrinho() {
        modeloCarrinho.setRowCount(0);
        Carrinho carrinho = cliente.getCarrinho();
        for (ItemCarrinho item : carrinho.getItens()) {
            Produto p = item.getProduto();
            modeloCarrinho.addRow(new Object[]{
                    p.getCodigo(),
                    p.getNome(),
                    p.getTipoProduto(),
                    EstiloUI.formatarMoeda(item.getPrecoUnitario()),
                    item.getQuantidade(),
                    EstiloUI.formatarMoeda(item.getSubTotal())
            });
        }
        // Mostra a quantidade de itens no título da aba do carrinho
        int qtdItens = carrinho.getItens().size();
        abas.setTitleAt(1, qtdItens > 0 ? "Carrinho de Compras (" + qtdItens + ")" : "Carrinho de Compras");
        atualizarResumoValores();
    }

    // Instancia a subclasse de FormaPagamento correspondente à opção escolhida na tela
    private FormaPagamento construirFormaPagamentoSelecionada() {
        if (rbPix.isSelected()) {
            return new PagamentoPix();
        } else if (rbCartao.isSelected()) {
            int parcelas = cbParcelas.getSelectedIndex() + 1;
            return new PagamentoCartao(parcelas);
        } else {
            return new PagamentoBoleto();
        }
    }

    // Recalcula e exibe subtotal, frete, detalhes de parcelamento/desconto e valor final
    private void atualizarResumoValores() {
        Carrinho carrinho = cliente.getCarrinho();
        FormaPagamento fp = construirFormaPagamentoSelecionada();

        if (carrinho.estaVazio()) {
            lblSubtotal.setText("Subtotal dos produtos: R$ 0,00");
            lblFrete.setText("Frete: R$ 0,00");
            lblDetalhesPag.setText(fp.obterDetalhesPagamento());
            lblValorFinal.setText("Total Final: R$ 0,00");
            return;
        }

        double subtotal = carrinho.calcularSubTotal();
        double frete = carrinho.calcularFreteTotal();
        double valorFinal = carrinho.calcularValorFinal(fp);

        lblSubtotal.setText("Subtotal dos produtos: " + EstiloUI.formatarMoeda(subtotal));
        if (frete == 0.0) {
            lblFrete.setText("Frete: GRÁTIS (R$ 0,00)");
        } else {
            lblFrete.setText("Frete: " + EstiloUI.formatarMoeda(frete));
        }

        // Usa downcasting para detalhar o valor das parcelas quando for cartão de crédito
        String detalhes = fp.obterDetalhesPagamento();
        if (fp instanceof PagamentoCartao) {
            PagamentoCartao cartao = (PagamentoCartao) fp;
            double parcela = valorFinal / cartao.getParcelas();
            detalhes += " — " + cartao.getParcelas() + "x de " + EstiloUI.formatarMoeda(parcela);
        }
        lblDetalhesPag.setText(detalhes);
        lblValorFinal.setText("Total Final: " + EstiloUI.formatarMoeda(valorFinal));
    }

    // Altera a quantidade do item selecionado no carrinho validando o estoque
    private void alterarQuantidadeSelecionada() {
        int row = tabelaCarrinho.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item no carrinho.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabelaCarrinho.convertRowIndexToModel(row);
        int codigo = (int) modeloCarrinho.getValueAt(modelRow, 0);
        int novaQtd = (int) spnQtdAlterar.getValue();

        try {
            cliente.getCarrinho().alterarQuantidade(codigo, novaQtd);
            atualizarTabelaCarrinho();
        } catch (EstoqueInsuficienteException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro ao Alterar Quantidade", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Remove do carrinho o item atualmente selecionado na tabela
    private void removerItemSelecionado() {
        int row = tabelaCarrinho.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item no carrinho para remover.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabelaCarrinho.convertRowIndexToModel(row);
        int codigo = (int) modeloCarrinho.getValueAt(modelRow, 0);
        cliente.getCarrinho().removerProduto(codigo);
        atualizarTabelaCarrinho();
    }

    // Confirma e finaliza a compra, baixa estoque, exibe o resumo do pedido e abre Meus Pedidos
    private void finalizarPedido() {
        if (cliente.getCarrinho().estaVazio()) {
            JOptionPane.showMessageDialog(this, "Seu carrinho está vazio!",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FormaPagamento pagamento = construirFormaPagamentoSelecionada();
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Confirmar a finalização do pedido no valor de "
                        + EstiloUI.formatarMoeda(cliente.getCarrinho().calcularValorFinal(pagamento))
                        + "?\n" + pagamento.obterDetalhesPagamento(),
                "Confirmar Compra", JOptionPane.YES_NO_OPTION);

        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Registra o pedido, atualiza estoques e persiste em arquivo .txt
            Pedido pedido = sistema.getPedidoService().finalizarPedido(cliente, pagamento);
            atualizarTabelaCatalogo();
            atualizarTabelaCarrinho();
            atualizarTabelaPedidos();

            // Exibe o resumo completo do pedido finalizado
            EstiloUI.exibirTextoEmDialogo(this,
                    "Pedido #" + pedido.getId() + " Finalizado com Sucesso!",
                    pedido.gerarResumo());

            // Direciona automaticamente para a aba Meus Pedidos
            abas.setSelectedIndex(2);
        } catch (PedidoInvalidoException | EstoqueInsuficienteException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro na Finalização", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro ao Salvar Pedido", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Recarrega a tabela de pedidos listando apenas os pedidos do cliente autenticado
    private void atualizarTabelaPedidos() {
        modeloPedidos.setRowCount(0);
        List<Pedido> pedidos = sistema.getPedidoService().listarPorCliente(cliente);
        for (Pedido p : pedidos) {
            modeloPedidos.addRow(new Object[]{
                    p.getId(),
                    p.getDataHoraFormatada(),
                    p.getItens().size() + " item(ns)",
                    p.getFormaPagamento().getNome(),
                    EstiloUI.formatarMoeda(p.getSubtotal()),
                    EstiloUI.formatarMoeda(p.getFrete()),
                    EstiloUI.formatarMoeda(p.getValorFinal()),
                    p.getStatus().getDescricao()
            });
        }
    }

    // Abre o diálogo com o resumo completo (itens, valores e links digitais) do pedido selecionado
    private void visualizarResumoPedidoSelecionado() {
        int row = tabelaPedidos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabelaPedidos.convertRowIndexToModel(row);
        int pedidoId = (int) modeloPedidos.getValueAt(modelRow, 0);

        try {
            Pedido pedido = sistema.getPedidoService().buscarPorId(pedidoId);
            EstiloUI.exibirTextoEmDialogo(this, "Resumo do Pedido #" + pedidoId, pedido.gerarResumo());
        } catch (PedidoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Cancela o pedido selecionado (se permitido) e devolve os produtos físicos ao estoque
    private void cancelarPedidoSelecionado() {
        int row = tabelaPedidos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido para cancelar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabelaPedidos.convertRowIndexToModel(row);
        int pedidoId = (int) modeloPedidos.getValueAt(modelRow, 0);

        int confirma = JOptionPane.showConfirmDialog(this,
                "Deseja realmente cancelar o Pedido #" + pedidoId
                        + "?\nOs produtos físicos reservados serão devolvidos ao estoque.",
                "Confirmar Cancelamento", JOptionPane.YES_NO_OPTION);
        if (confirma != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            sistema.getPedidoService().cancelarPedido(pedidoId, cliente);
            atualizarTabelaPedidos();
            atualizarTabelaCatalogo();
            JOptionPane.showMessageDialog(this,
                    "Pedido #" + pedidoId + " cancelado com sucesso! Estoque atualizado.",
                    "Pedido Cancelado", JOptionPane.INFORMATION_MESSAGE);
        } catch (PedidoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cancelamento não permitido", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }
}

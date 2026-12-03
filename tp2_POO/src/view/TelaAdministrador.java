package view;

import exception.PedidoInvalidoException;
import exception.PersistenciaException;
import exception.ProdutoNaoEncontradoException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Administrador;
import model.Pedido;
import model.Produto;
import model.ProdutoDigital;
import model.StatusPedido;
import service.LojaSistema;

// Tela principal do perfil Administrador com abas de Produtos, Pedidos e Relatórios
public class TelaAdministrador extends JFrame {
    // Referência aos serviços e ao administrador autenticado
    private final LojaSistema sistema;
    private final Administrador administrador;

    // Container de abas do painel administrativo
    private final JTabbedPane abas;

    // Componentes da aba Gerenciar Produtos
    private JTextField txtBuscaProd;
    private JComboBox<String> cbTipoProd;
    private DefaultTableModel modeloProdutos;
    private JTable tabelaProdutos;

    // Componentes da aba Gerenciar Pedidos
    private JComboBox<String> cbFiltroStatus;
    private DefaultTableModel modeloPedidos;
    private JTable tabelaPedidos;
    private JComboBox<StatusPedido> cbNovoStatus;

    // Componente da aba Relatórios do Sistema
    private JTextArea txtRelatorio;

    // Constrói a janela administrativa e carrega tabelas e relatório iniciais
    public TelaAdministrador(LojaSistema sistema, Administrador administrador) {
        this.sistema = sistema;
        this.administrador = administrador;

        // Configurações básicas da janela
        setTitle("Loja Virtual - Painel Administrativo (" + administrador.getNome() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 670);
        setMinimumSize(new Dimension(920, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Adiciona cabeçalho com identificação do admin e botão de logout
        add(criarCabecalho(), BorderLayout.NORTH);

        // Cria as 3 abas administrativas
        abas = new JTabbedPane();
        abas.setFont(EstiloUI.FONTE_NEGRITO);
        abas.addTab("Gerenciar Produtos", criarAbaProdutos());
        abas.addTab("Gerenciar Pedidos", criarAbaPedidos());
        abas.addTab("Relatórios do Sistema", criarAbaRelatorios());

        // Atualiza os dados automaticamente ao trocar de aba
        abas.addChangeListener(e -> {
            int idx = abas.getSelectedIndex();
            if (idx == 0) {
                atualizarTabelaProdutos();
            } else if (idx == 1) {
                atualizarTabelaPedidos();
            } else if (idx == 2) {
                atualizarRelatorio();
            }
        });

        add(abas, BorderLayout.CENTER);

        // Carrega o conteúdo inicial das três abas
        atualizarTabelaProdutos();
        atualizarTabelaPedidos();
        atualizarRelatorio();
    }

    // Cria a barra superior com o nome do administrador e botão Sair
    private JPanel criarCabecalho() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(EstiloUI.COR_FUNDO_CABECALHO);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblTitulo = new JLabel(
                "Painel Administrativo — " + administrador.getNome() + " [" + administrador.getTipoPerfil() + "]");
        lblTitulo.setFont(EstiloUI.FONTE_TITULO);
        lblTitulo.setForeground(Color.WHITE);

        // Encerra a sessão administrativa e retorna à tela de login
        JButton btnSair = EstiloUI.criarBotao("Sair (Logout)", EstiloUI.COR_PERIGO);
        btnSair.addActionListener(e -> {
            dispose();
            new TelaLogin(sistema).setVisible(true);
        });

        header.add(lblTitulo, BorderLayout.WEST);
        header.add(btnSair, BorderLayout.EAST);
        return header;
    }

    // Monta a aba de CRUD de produtos com pesquisa, tabela e botões Novo/Editar/Remover
    private JPanel criarAbaProdutos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Barra superior de pesquisa por termo e tipo
        JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        painelBusca.setBorder(BorderFactory.createTitledBorder("Pesquisar Produtos"));

        txtBuscaProd = new JTextField(22);
        txtBuscaProd.setFont(EstiloUI.FONTE_PADRAO);
        cbTipoProd = new JComboBox<>(new String[]{"Todos", "Físico", "Digital"});
        cbTipoProd.setFont(EstiloUI.FONTE_PADRAO);

        JButton btnFiltrar = EstiloUI.criarBotao("Filtrar", EstiloUI.COR_PRIMARIA);
        JButton btnLimpar = EstiloUI.criarBotao("Limpar", EstiloUI.COR_SECUNDARIA);

        btnFiltrar.addActionListener(e -> atualizarTabelaProdutos());
        btnLimpar.addActionListener(e -> {
            txtBuscaProd.setText("");
            cbTipoProd.setSelectedIndex(0);
            atualizarTabelaProdutos();
        });

        painelBusca.add(new JLabel("Termo (nome/código):"));
        painelBusca.add(txtBuscaProd);
        painelBusca.add(new JLabel("Tipo:"));
        painelBusca.add(cbTipoProd);
        painelBusca.add(btnFiltrar);
        painelBusca.add(btnLimpar);

        // Tabela somente leitura exibindo todos os produtos cadastrados
        modeloProdutos = new DefaultTableModel(
                new String[]{"Código", "Nome", "Tipo", "Categoria", "Preço", "Estoque", "Atributos Específicos"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaProdutos = new JTable(modeloProdutos);
        EstiloUI.configurarTabela(tabelaProdutos);
        tabelaProdutos.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabelaProdutos.getColumnModel().getColumn(1).setPreferredWidth(210);
        tabelaProdutos.getColumnModel().getColumn(2).setPreferredWidth(65);
        tabelaProdutos.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabelaProdutos.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabelaProdutos.getColumnModel().getColumn(5).setPreferredWidth(75);
        tabelaProdutos.getColumnModel().getColumn(6).setPreferredWidth(260);

        // Barra inferior com os botões de cadastro, edição e remoção
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnNovo = EstiloUI.criarBotao("Novo Produto", EstiloUI.COR_SUCESSO);
        JButton btnEditar = EstiloUI.criarBotao("Editar Selecionado", EstiloUI.COR_PRIMARIA);
        JButton btnRemover = EstiloUI.criarBotao("Remover Selecionado", EstiloUI.COR_PERIGO);

        btnNovo.addActionListener(e -> abrirDialogNovoProduto());
        btnEditar.addActionListener(e -> abrirDialogEditarProduto());
        btnRemover.addActionListener(e -> removerProdutoSelecionado());

        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnRemover);

        painel.add(painelBusca, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaProdutos), BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        return painel;
    }

    // Monta a aba de gerenciamento de pedidos com filtro por status e ações administrativas
    private JPanel criarAbaPedidos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Barra superior para filtrar pedidos por situação
        JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        painelFiltro.setBorder(BorderFactory.createTitledBorder("Filtrar Pedidos"));

        cbFiltroStatus = new JComboBox<>(new String[]{
                "Todos",
                StatusPedido.AGUARDANDO_PAGAMENTO.getDescricao(),
                StatusPedido.PAGO.getDescricao(),
                StatusPedido.ENVIADO.getDescricao(),
                StatusPedido.CANCELADO.getDescricao()
        });
        cbFiltroStatus.setFont(EstiloUI.FONTE_PADRAO);
        cbFiltroStatus.addActionListener(e -> atualizarTabelaPedidos());

        JButton btnRecarregar = EstiloUI.criarBotao("Atualizar Lista", EstiloUI.COR_SECUNDARIA);
        btnRecarregar.addActionListener(e -> atualizarTabelaPedidos());

        painelFiltro.add(new JLabel("Situação:"));
        painelFiltro.add(cbFiltroStatus);
        painelFiltro.add(btnRecarregar);

        // Tabela com todos os pedidos de todos os clientes
        modeloPedidos = new DefaultTableModel(
                new String[]{"Pedido #", "Data/Hora", "Cliente", "Pagamento", "Subtotal", "Frete", "Valor Final", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaPedidos = new JTable(modeloPedidos);
        EstiloUI.configurarTabela(tabelaPedidos);

        // Barra inferior com seletor de status, confirmação de pagamento, cancelamento e resumo
        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        painelAcoes.setBorder(BorderFactory.createTitledBorder("Atualizar Situação do Pedido Selecionado"));

        cbNovoStatus = new JComboBox<>(StatusPedido.values());
        cbNovoStatus.setFont(EstiloUI.FONTE_PADRAO);

        JButton btnAtualizarStatus = EstiloUI.criarBotao("Aplicar Novo Status", EstiloUI.COR_PRIMARIA);
        JButton btnConfirmarBoleto = EstiloUI.criarBotao("Confirmar Pagamento", EstiloUI.COR_SUCESSO);
        JButton btnCancelarPedido = EstiloUI.criarBotao("Cancelar Pedido", EstiloUI.COR_PERIGO);
        JButton btnVerResumo = EstiloUI.criarBotao("Ver Resumo", EstiloUI.COR_SECUNDARIA);

        btnAtualizarStatus.addActionListener(e -> atualizarStatusSelecionado());
        btnConfirmarBoleto.addActionListener(e -> confirmarPagamentoSelecionado());
        btnCancelarPedido.addActionListener(e -> cancelarPedidoSelecionado());
        btnVerResumo.addActionListener(e -> visualizarResumoPedido());

        painelAcoes.add(new JLabel("Novo status:"));
        painelAcoes.add(cbNovoStatus);
        painelAcoes.add(btnAtualizarStatus);
        painelAcoes.add(btnConfirmarBoleto);
        painelAcoes.add(btnCancelarPedido);
        painelAcoes.add(btnVerResumo);

        painel.add(painelFiltro, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaPedidos), BorderLayout.CENTER);
        painel.add(painelAcoes, BorderLayout.SOUTH);
        return painel;
    }

    // Monta a aba de relatórios exibindo os indicadores gerenciais em área de texto monoespaçada
    private JPanel criarAbaRelatorios() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        txtRelatorio = new JTextArea();
        txtRelatorio.setEditable(false);
        txtRelatorio.setFont(EstiloUI.FONTE_MONO);
        txtRelatorio.setMargin(new java.awt.Insets(10, 12, 10, 12));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        JButton btnAtualizar = EstiloUI.criarBotao("Atualizar Relatório", EstiloUI.COR_PRIMARIA);
        btnAtualizar.addActionListener(e -> atualizarRelatorio());
        painelBotoes.add(btnAtualizar);

        painel.add(new JScrollPane(txtRelatorio), BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        return painel;
    }

    // Recarrega a tabela de produtos aplicando o termo de busca e o filtro de tipo
    private void atualizarTabelaProdutos() {
        modeloProdutos.setRowCount(0);
        String termo = txtBuscaProd.getText();
        String tipo = (String) cbTipoProd.getSelectedItem();

        List<Produto> produtos = sistema.getProdutoService().filtrarProdutos(termo, "Todas", tipo);
        for (Produto p : produtos) {
            String estoqueStr = (p instanceof ProdutoDigital) ? "Ilimitado" : String.valueOf(p.getEstoque());
            modeloProdutos.addRow(new Object[]{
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

    // Abre o formulário modal para cadastrar um novo produto
    private void abrirDialogNovoProduto() {
        DialogProdutoForm dialog = new DialogProdutoForm(this, sistema, null);
        dialog.setVisible(true);
        if (dialog.isSalvo()) {
            atualizarTabelaProdutos();
        }
    }

    // Abre o formulário modal preenchido com os dados do produto selecionado para edição
    private void abrirDialogEditarProduto() {
        int row = tabelaProdutos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela para editar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabelaProdutos.convertRowIndexToModel(row);
        int codigo = (int) modeloProdutos.getValueAt(modelRow, 0);

        try {
            Produto p = sistema.getProdutoService().buscarPorCodigo(codigo);
            DialogProdutoForm dialog = new DialogProdutoForm(this, sistema, p);
            dialog.setVisible(true);
            if (dialog.isSalvo()) {
                atualizarTabelaProdutos();
            }
        } catch (ProdutoNaoEncontradoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Solicita confirmação e remove do catálogo o produto selecionado na tabela
    private void removerProdutoSelecionado() {
        int row = tabelaProdutos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto para remover.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabelaProdutos.convertRowIndexToModel(row);
        int codigo = (int) modeloProdutos.getValueAt(modelRow, 0);
        String nome = (String) modeloProdutos.getValueAt(modelRow, 1);

        int confirma = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja remover o produto [" + codigo + "] " + nome + "?",
                "Confirmar Remoção", JOptionPane.YES_NO_OPTION);
        if (confirma != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            sistema.getProdutoService().removerProduto(codigo);
            atualizarTabelaProdutos();
            JOptionPane.showMessageDialog(this, "Produto removido com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (ProdutoNaoEncontradoException | PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Recarrega a tabela de pedidos respeitando o filtro de situação selecionado
    private void atualizarTabelaPedidos() {
        modeloPedidos.setRowCount(0);
        String filtro = (String) cbFiltroStatus.getSelectedItem();

        List<Pedido> pedidos = sistema.getPedidoService().listarTodos();
        for (Pedido p : pedidos) {
            if (!"Todos".equals(filtro) && !p.getStatus().getDescricao().equals(filtro)) {
                continue;
            }
            modeloPedidos.addRow(new Object[]{
                    p.getId(),
                    p.getDataHoraFormatada(),
                    p.getCliente().getNome() + " (" + p.getCliente().getLogin() + ")",
                    p.getFormaPagamento().getNome(),
                    EstiloUI.formatarMoeda(p.getSubtotal()),
                    EstiloUI.formatarMoeda(p.getFrete()),
                    EstiloUI.formatarMoeda(p.getValorFinal()),
                    p.getStatus().getDescricao()
            });
        }
    }

    // Obtém o ID do pedido selecionado na tabela (ou exibe aviso se nenhum estiver selecionado)
    private Integer obterIdPedidoSelecionado() {
        int row = tabelaPedidos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = tabelaPedidos.convertRowIndexToModel(row);
        return (int) modeloPedidos.getValueAt(modelRow, 0);
    }

    // Aplica ao pedido selecionado o novo status escolhido no JComboBox
    private void atualizarStatusSelecionado() {
        Integer id = obterIdPedidoSelecionado();
        if (id == null) {
            return;
        }
        StatusPedido novoStatus = (StatusPedido) cbNovoStatus.getSelectedItem();

        try {
            sistema.getPedidoService().atualizarStatusPedido(id, novoStatus, administrador);
            atualizarTabelaPedidos();
            atualizarTabelaProdutos();
            JOptionPane.showMessageDialog(this,
                    "Status do Pedido #" + id + " atualizado para '" + novoStatus.getDescricao() + "'.",
                    "Status Atualizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (PedidoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Operação não permitida", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Atalho para marcar rapidamente um pedido (ex.: boleto) como PAGO
    private void confirmarPagamentoSelecionado() {
        Integer id = obterIdPedidoSelecionado();
        if (id == null) {
            return;
        }
        try {
            sistema.getPedidoService().atualizarStatusPedido(id, StatusPedido.PAGO, administrador);
            atualizarTabelaPedidos();
            JOptionPane.showMessageDialog(this,
                    "Pagamento do Pedido #" + id + " confirmado com sucesso!",
                    "Pagamento Confirmado", JOptionPane.INFORMATION_MESSAGE);
        } catch (PedidoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Cancela o pedido selecionado como administrador e devolve produtos físicos ao estoque
    private void cancelarPedidoSelecionado() {
        Integer id = obterIdPedidoSelecionado();
        if (id == null) {
            return;
        }
        int confirma = JOptionPane.showConfirmDialog(this,
                "Confirmar cancelamento do Pedido #" + id + "?\nAs quantidades de produtos físicos serão devolvidas ao estoque.",
                "Cancelar Pedido", JOptionPane.YES_NO_OPTION);
        if (confirma != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            sistema.getPedidoService().cancelarPedido(id, administrador);
            atualizarTabelaPedidos();
            atualizarTabelaProdutos();
            JOptionPane.showMessageDialog(this,
                    "Pedido #" + id + " cancelado e estoque atualizado.",
                    "Pedido Cancelado", JOptionPane.INFORMATION_MESSAGE);
        } catch (PedidoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cancelamento não permitido", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Exibe o resumo completo do pedido selecionado em uma janela modal
    private void visualizarResumoPedido() {
        Integer id = obterIdPedidoSelecionado();
        if (id == null) {
            return;
        }
        try {
            Pedido pedido = sistema.getPedidoService().buscarPorId(id);
            EstiloUI.exibirTextoEmDialogo(this, "Resumo do Pedido #" + id, pedido.gerarResumo());
        } catch (PedidoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Solicita o relatório atualizado ao RelatorioService e exibe na área de texto
    private void atualizarRelatorio() {
        txtRelatorio.setText(sistema.getRelatorioService().gerarRelatorioCompleto());
        txtRelatorio.setCaretPosition(0);
    }
}

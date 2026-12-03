package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;

// Classe utilitária com cores, fontes e helpers padronizados para as telas Swing
public final class EstiloUI {
    // Paleta de cores usada em botões e cabeçalhos
    public static final Color COR_PRIMARIA = new Color(33, 97, 140);
    public static final Color COR_SUCESSO = new Color(30, 132, 73);
    public static final Color COR_PERIGO = new Color(176, 58, 46);
    public static final Color COR_SECUNDARIA = new Color(93, 109, 126);
    public static final Color COR_FUNDO_CABECALHO = new Color(27, 79, 114);
    public static final Color COR_FUNDO_CLARO = new Color(245, 247, 250);

    // Fontes padronizadas para títulos, textos e relatórios
    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONTE_PADRAO = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONTE_NEGRITO = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONTE_MONO = new Font("Monospaced", Font.PLAIN, 12);

    // Padrão brasileiro para formatação de moeda
    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    // Construtor privado para impedir instanciação desta classe utilitária
    private EstiloUI() {
    }

    // Configura o tema Nimbus (ou o tema nativo do sistema operacional)
    public static void aplicarLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Mantém o tema padrão do Java caso ocorra alguma falha
        }
    }

    // Formata um valor numérico para o padrão monetário brasileiro (ex.: R$ 10,00)
    public static String formatarMoeda(double valor) {
        return String.format(LOCALE_BR, "R$ %.2f", valor);
    }

    // Cria um botão estilizado com texto branco e cor de fundo personalizada
    public static JButton criarBotao(String texto, Color corFundo) {
        JButton btn = new JButton(texto);
        btn.setFont(FONTE_NEGRITO);
        btn.setBackground(corFundo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return btn;
    }

    // Padroniza altura das linhas, fonte, seleção única e ordenação de uma JTable
    public static void configurarTabela(JTable tabela) {
        tabela.setFont(FONTE_PADRAO);
        tabela.setRowHeight(26);
        tabela.getTableHeader().setFont(FONTE_NEGRITO);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
    }

    // Exibe um texto longo (como resumo de pedido) em uma janela modal com barra de rolagem
    public static void exibirTextoEmDialogo(Component pai, String titulo, String conteudo) {
        JTextArea area = new JTextArea(conteudo);
        area.setFont(FONTE_MONO);
        area.setEditable(false);
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(620, 420));
        JOptionPane.showMessageDialog(pai, scroll, titulo, JOptionPane.INFORMATION_MESSAGE);
    }
}

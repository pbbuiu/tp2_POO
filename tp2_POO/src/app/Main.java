package app;

import exception.PersistenciaException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import service.LojaSistema;
import view.EstiloUI;
import view.TelaLogin;

// Classe principal que inicia a aplicação da Loja Virtual
public class Main {

    // Ponto de entrada do programa
    public static void main(String[] args) {
        // Aplica o tema visual padrão (Nimbus) antes de abrir as janelas
        EstiloUI.aplicarLookAndFeel();

        // Garante que a interface gráfica Swing seja criada na thread de eventos (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Inicializa repositórios, carrega os arquivos .txt e os serviços da loja
                LojaSistema sistema = new LojaSistema();
                // Cria e exibe a tela inicial de login
                TelaLogin telaLogin = new TelaLogin(sistema);
                telaLogin.setVisible(true);
            } catch (PersistenciaException ex) {
                // Exibe erro caso falhe o carregamento ou criação dos arquivos de dados
                JOptionPane.showMessageDialog(null,
                        "Não foi possível inicializar os dados da loja:\n" + ex.getMessage(),
                        "Erro Crítico de Inicialização",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

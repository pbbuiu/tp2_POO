package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
import model.StatusPedido;
import repository.PedidoRepository;
import repository.ProdutoRepository;
import repository.UsuarioRepository;

// Serviço responsável pela geração de relatórios gerenciais para o administrador.
public class RelatorioService {
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public RelatorioService(UsuarioRepository usuarioRepository,
                            ProdutoRepository produtoRepository,
                            PedidoRepository pedidoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // Gera um relatório gerencial completo contendo faturamento, pedidos por status, formas de pagamento, ranking de produtos vendidos e situação do estoque.
    public String gerarRelatorioCompleto() {
        Locale ptBR = Locale.forLanguageTag("pt-BR");
        List<Pedido> pedidos = pedidoRepository.listarTodos();
        List<Produto> produtos = produtoRepository.listarTodos();
        List<Cliente> clientes = usuarioRepository.listarClientes();

        Map<StatusPedido, Integer> contagemStatus = new EnumMap<>(StatusPedido.class);
        for (StatusPedido s : StatusPedido.values()) {
            contagemStatus.put(s, 0);
        }

        double faturamentoConfirmado = 0.0;
        double valorAguardando = 0.0;
        double valorCancelado = 0.0;
        int qtdConfirmados = 0;

        int qtdPix = 0, qtdCartao = 0, qtdBoleto = 0;
        double totalPix = 0.0, totalCartao = 0.0, totalBoleto = 0.0;

        Map<String, Integer> unidadesVendidasPorProduto = new HashMap<>();
        Map<String, Double> receitaPorProduto = new HashMap<>();
        Map<String, Integer> pedidosPorCliente = new HashMap<>();

        for (Pedido p : pedidos) {
            StatusPedido st = p.getStatus();
            contagemStatus.put(st, contagemStatus.get(st) + 1);

            String nomeCli = p.getCliente().getNome() + " (" + p.getCliente().getLogin() + ")";
            pedidosPorCliente.put(nomeCli, pedidosPorCliente.getOrDefault(nomeCli, 0) + 1);

            if (st == StatusPedido.PAGO || st == StatusPedido.ENVIADO) {
                faturamentoConfirmado += p.getValorFinal();
                qtdConfirmados++;
            } else if (st == StatusPedido.AGUARDANDO_PAGAMENTO) {
                valorAguardando += p.getValorFinal();
            } else if (st == StatusPedido.CANCELADO) {
                valorCancelado += p.getValorFinal();
            }

            if (st != StatusPedido.CANCELADO) {
                FormaPagamento fp = p.getFormaPagamento();
                if (fp instanceof PagamentoPix) {
                    qtdPix++;
                    totalPix += p.getValorFinal();
                } else if (fp instanceof PagamentoCartao) {
                    qtdCartao++;
                    totalCartao += p.getValorFinal();
                } else if (fp instanceof PagamentoBoleto) {
                    qtdBoleto++;
                    totalBoleto += p.getValorFinal();
                }

                for (ItemCarrinho item : p.getItens()) {
                    String chaveProd = "[" + item.getProduto().getCodigo() + "] " + item.getProduto().getNome();
                    unidadesVendidasPorProduto.put(chaveProd,
                            unidadesVendidasPorProduto.getOrDefault(chaveProd, 0) + item.getQuantidade());
                    receitaPorProduto.put(chaveProd,
                            receitaPorProduto.getOrDefault(chaveProd, 0.0) + item.getSubTotal());
                }
            }
        }

        double ticketMedio = (qtdConfirmados > 0) ? (faturamentoConfirmado / qtdConfirmados) : 0.0;

        int totalFisicos = 0;
        int totalDigitais = 0;
        List<ProdutoFisico> estoqueBaixo = new ArrayList<>();

        for (Produto prod : produtos) {
            if (prod instanceof ProdutoFisico) {
                totalFisicos++;
                ProdutoFisico pf = (ProdutoFisico) prod; // Downcasting para inspecionar estoque físico
                if (pf.getEstoque() <= 5) {
                    estoqueBaixo.add(pf);
                }
            } else if (prod instanceof ProdutoDigital) {
                totalDigitais++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("              RELATÓRIO GERENCIAL - LOJA VIRTUAL\n");
        sb.append("==================================================================\n\n");

        sb.append("1. RESUMO FINANCEIRO E DE PEDIDOS\n");
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format(ptBR, "  Total de pedidos registrados : %d\n", pedidos.size()));
        sb.append(String.format(ptBR, "  - Aguardando Pagamento       : %d\n", contagemStatus.get(StatusPedido.AGUARDANDO_PAGAMENTO)));
        sb.append(String.format(ptBR, "  - Pagos                      : %d\n", contagemStatus.get(StatusPedido.PAGO)));
        sb.append(String.format(ptBR, "  - Enviados                   : %d\n", contagemStatus.get(StatusPedido.ENVIADO)));
        sb.append(String.format(ptBR, "  - Cancelados                 : %d\n", contagemStatus.get(StatusPedido.CANCELADO)));
        sb.append(String.format(ptBR, "  Faturamento confirmado       : R$ %.2f\n", faturamentoConfirmado));
        sb.append(String.format(ptBR, "  Aguardando pagamento (boleto): R$ %.2f\n", valorAguardando));
        sb.append(String.format(ptBR, "  Total cancelado              : R$ %.2f\n", valorCancelado));
        sb.append(String.format(ptBR, "  Ticket médio (confirmados)   : R$ %.2f\n\n", ticketMedio));

        sb.append("2. PEDIDOS ATIVOS POR FORMA DE PAGAMENTO\n");
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format(ptBR, "  Pix               : %d pedido(s) | Total: R$ %.2f\n", qtdPix, totalPix));
        sb.append(String.format(ptBR, "  Cartão de Crédito : %d pedido(s) | Total: R$ %.2f\n", qtdCartao, totalCartao));
        sb.append(String.format(ptBR, "  Boleto Bancário   : %d pedido(s) | Total: R$ %.2f\n\n", qtdBoleto, totalBoleto));

        sb.append("3. RANKING DE PRODUTOS MAIS VENDIDOS (PEDIDOS NÃO CANCELADOS)\n");
        sb.append("------------------------------------------------------------------\n");
        if (unidadesVendidasPorProduto.isEmpty()) {
            sb.append("  Nenhuma venda registrada até o momento.\n\n");
        } else {
            List<Map.Entry<String, Integer>> ranking = new ArrayList<>(unidadesVendidasPorProduto.entrySet());
            ranking.sort(Comparator.comparingInt(Map.Entry<String, Integer>::getValue).reversed());
            int pos = 1;
            for (Map.Entry<String, Integer> entry : ranking) {
                double receita = receitaPorProduto.getOrDefault(entry.getKey(), 0.0);
                sb.append(String.format(ptBR, "  %d. %-40s | %2d un. | R$ %.2f\n",
                        pos++, entry.getKey(), entry.getValue(), receita));
            }
            sb.append("\n");
        }

        sb.append("4. CATÁLOGO E SITUAÇÃO DO ESTOQUE\n");
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format(ptBR, "  Total de produtos cadastrados: %d (%d físicos, %d digitais)\n",
                produtos.size(), totalFisicos, totalDigitais));
        if (estoqueBaixo.isEmpty()) {
            sb.append("  Nenhum produto físico com estoque crítico (<= 5 unidades).\n\n");
        } else {
            sb.append("  ALERTA - Produtos físicos com estoque baixo (<= 5 un.):\n");
            for (ProdutoFisico pf : estoqueBaixo) {
                sb.append(String.format(ptBR, "    * [%d] %s — Estoque atual: %d un. (Peso: %.2f kg)\n",
                        pf.getCodigo(), pf.getNome(), pf.getEstoque(), pf.getPeso()));
            }
            sb.append("\n");
        }

        sb.append("5. CLIENTES CADASTRADOS\n");
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format(ptBR, "  Total de clientes: %d\n", clientes.size()));
        for (Cliente c : clientes) {
            String chave = c.getNome() + " (" + c.getLogin() + ")";
            int qtdPed = pedidosPorCliente.getOrDefault(chave, 0);
            sb.append(String.format(ptBR, "  - %-35s | %d pedido(s)\n", chave, qtdPed));
        }

        sb.append("\n==================================================================");
        return sb.toString();
    }
}

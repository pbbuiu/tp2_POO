package model;

import exception.PedidoInvalidoException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;


//Representa um pedido finalizado por um cliente na loja virtual.
 
public class Pedido {
    public static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private Cliente cliente;
    private List<ItemCarrinho> itens;
    private FormaPagamento formaPagamento;
    private StatusPedido status;
    private LocalDateTime dataHora;
    private double subtotal;
    private double frete;
    private double valorFinal;

    
    //Cria um novo pedido a partir de um carrinho preenchido e da forma de pagamento escolhida.
     
    public Pedido(int id, Cliente cliente, Carrinho carrinho, FormaPagamento formaPagamento)
            throws PedidoInvalidoException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID do pedido deve ser positivo.");
        }
        if (cliente == null) {
            throw new PedidoInvalidoException("O pedido precisa estar associado a um cliente.");
        }
        if (carrinho == null || carrinho.estaVazio()) {
            throw new PedidoInvalidoException("Não é possível finalizar um pedido com o carrinho vazio.");
        }
        if (formaPagamento == null) {
            throw new PedidoInvalidoException("Selecione uma forma de pagamento válida.");
        }

        this.id = id;
        this.cliente = cliente;
        this.formaPagamento = formaPagamento;
        this.dataHora = LocalDateTime.now();

        // Copia os itens do carrinho preservando o preço unitário praticado na compra
        this.itens = new ArrayList<>();
        for (ItemCarrinho item : carrinho.getItens()) {
            this.itens.add(ItemCarrinho.criarParaHistorico(
                    item.getProduto(), item.getQuantidade(), item.getProduto().getPreco()));
        }

        this.subtotal = carrinho.calcularSubTotal();
        this.frete = carrinho.calcularFreteTotal();
        this.valorFinal = carrinho.calcularValorFinal(formaPagamento);

        //Boleto permanece aguardando confirmação de pagamento após a confirmação de um pedido
        if (formaPagamento instanceof PagamentoBoleto) {
            this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
        } else {
            this.status = StatusPedido.PAGO;
        }
    }

    
    //Construtor utilizado para reconstruir pedidos pré-cadastrados ou lidos de arquivo .txt
     
    public Pedido(int id, Cliente cliente, List<ItemCarrinho> itens, FormaPagamento formaPagamento, StatusPedido status, LocalDateTime dataHora, double subtotal, double frete, double valorFinal){
        this.id = id;
        this.cliente = cliente;
        this.itens = new ArrayList<>(itens);
        this.formaPagamento = formaPagamento;
        this.status = status;
        this.dataHora = (dataHora != null) ? dataHora : LocalDateTime.now();
        this.subtotal = subtotal;
        this.frete = frete;
        this.valorFinal = valorFinal;
    }

    
    //verifica se o pedido ainda pode ser cancelado conforme as regras do sistema.
     
    public boolean podeSerCancelado() {
        return this.status == StatusPedido.AGUARDANDO_PAGAMENTO || this.status == StatusPedido.PAGO;
    }

    
    //Cancela o pedido e devolve ao estoque as quantidades de produtos físicos comprados.
     
    public void cancelar() throws PedidoInvalidoException {
        if (this.status == StatusPedido.CANCELADO) {
            throw new PedidoInvalidoException("O pedido #" + this.id + " já está cancelado.");
        }
        if (this.status == StatusPedido.ENVIADO) {
            throw new PedidoInvalidoException("Não é possível cancelar o pedido #" + this.id + " porque ele já foi enviado.");
        }

        // Devolve ao estoque os produtos físicos ao estoque usando downcasting
        for (ItemCarrinho item : this.itens) {
            Produto produto = item.getProduto();
            if (produto instanceof ProdutoFisico) {
                ProdutoFisico fisico = (ProdutoFisico) produto;
                fisico.reporEstoque(item.getQuantidade());
            }
        }
        this.status = StatusPedido.CANCELADO;
    }

    
    //Atualiza a situação do pedido respeitando transições válidas.
     
    public void atualizarStatus(StatusPedido novoStatus) throws PedidoInvalidoException {
        if (novoStatus == null) {
            throw new PedidoInvalidoException("O novo status não pode ser nulo.");
        }
        if (this.status == novoStatus) {
            return;
        }
        if (this.status == StatusPedido.CANCELADO) {
            throw new PedidoInvalidoException("Não é possível alterar o status de um pedido já cancelado.");
        }
        if (novoStatus == StatusPedido.CANCELADO) {
            cancelar();
            return;
        }
        if (this.status == StatusPedido.ENVIADO && novoStatus != StatusPedido.ENVIADO) {
            throw new PedidoInvalidoException("Um pedido já enviado não pode retornar para '" + novoStatus + "'.");
        }
        if (this.status == StatusPedido.AGUARDANDO_PAGAMENTO && novoStatus == StatusPedido.ENVIADO) {
            throw new PedidoInvalidoException("Confirme o pagamento antes de marcar o pedido como enviado.");
        }
        this.status = novoStatus;
    }

    
    //Gera um resumo completo do pedido com itens, valores, frete e detalhes do pagamento.
     
    public String gerarResumo() {
        Locale ptBR = Locale.forLanguageTag("pt-BR");
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append(String.format("PEDIDO #%d\n", this.id));
        sb.append("Data/Hora: ").append(getDataHoraFormatada()).append("\n");
        sb.append("Cliente: ").append(this.cliente.getNome())
          .append(" (").append(this.cliente.getLogin()).append(")\n");
        sb.append("Status: ").append(this.status.getDescricao()).append("\n");
        sb.append("--------------------------------------------------\n");
        sb.append("ITENS DO PEDIDO:\n");

        for (ItemCarrinho item : this.itens) {
            Produto p = item.getProduto();
            sb.append(String.format(ptBR,
                    "  - %s [%s] | Qtd: %d | Unit: R$ %.2f | Subtotal: R$ %.2f\n",
                    p.getNome(), p.getTipoProduto(), item.getQuantidade(),
                    item.getPrecoUnitario(), item.getSubTotal()));

            // Downcasting para exibir o link de download de produtos digitais em pedidos pagos/enviados
            if (p instanceof ProdutoDigital
                    && (this.status == StatusPedido.PAGO || this.status == StatusPedido.ENVIADO)) {
                ProdutoDigital digital = (ProdutoDigital) p;
                sb.append("      Link de download: ").append(digital.getLink())
                  .append(String.format(ptBR, " (%.1f MB)\n", digital.getTamArquivoMB()));
            }
        }

        sb.append("--------------------------------------------------\n");
        sb.append(String.format(ptBR, "Subtotal dos produtos: R$ %.2f\n", this.subtotal));
        if (this.frete == 0.0) {
            sb.append("Frete: GRÁTIS (R$ 0,00)\n");
        } else {
            sb.append(String.format(ptBR, "Frete: R$ %.2f\n", this.frete));
        }

        sb.append(this.formaPagamento.obterDetalhesPagamento()).append("\n");

        // Downcasting para exibir o valor das parcelas no cartão de crédito
        if (this.formaPagamento instanceof PagamentoCartao) {
            PagamentoCartao cartao = (PagamentoCartao) this.formaPagamento;
            double valorParcela = this.valorFinal / cartao.getParcelas();
            sb.append(String.format(ptBR, "Parcelamento: %dx de R$ %.2f\n",
                    cartao.getParcelas(), valorParcela));
        }

        sb.append(String.format(ptBR, "VALOR FINAL: R$ %.2f\n", this.valorFinal));
        sb.append("==================================================");
        return sb.toString();
    }

    // Getters
    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemCarrinho> getItens() {
        return Collections.unmodifiableList(this.itens);
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getDataHoraFormatada() {
        return this.dataHora.format(FORMATADOR_DATA);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getFrete() {
        return frete;
    }

    public double getValorFinal() {
        return valorFinal;
    }

    @Override
    public String toString() {
        return String.format(Locale.forLanguageTag("pt-BR"),
                "Pedido #%d | %s | %s | R$ %.2f | %s",
                id, getDataHoraFormatada(), cliente.getNome(), valorFinal, status.getDescricao());
    }
}
